use lazy_static::lazy_static;
use sha3::{
    Shake256,
    digest::{ExtendableOutput, Update, XofReader},
};
use std::{
    io::Read,
    sync::{Mutex, RwLock},
};
use tap::{Pipe, Tap};

use rand::{TryRngCore, rngs::OsRng};
use std::sync::atomic::{AtomicUsize, Ordering};

const CHUNK_SIZE: usize = 64;
const CHUNK_COUNT: usize = 16;
const POOL_SIZE: usize = CHUNK_SIZE * CHUNK_COUNT;

lazy_static! {
    pub static ref ENTROPHY_POOL: EntrophyPool = EntrophyPool::new();
}

pub struct EntrophyPool {
    entry: Mutex<Shake256>,
    entry_count: AtomicUsize,
    main_pool: RwLock<[u8; POOL_SIZE]>,
    update_round: AtomicUsize,
    read_count: AtomicUsize,
}

fn fill_with_rng(pool: &mut [u8]) {
    OsRng.try_fill_bytes(pool).ok();
}

fn init_hasher<T: Update>(hasher: &mut T) {
    let mut init_entry = [0u8; 128];
    fill_with_rng(&mut init_entry);
    hasher.update(&init_entry);
}

impl EntrophyPool {
    fn new() -> Self {
        let mut pool = [0u8; POOL_SIZE];
        fill_with_rng(&mut pool);

        Self {
            entry: Mutex::new(Shake256::default().tap_mut(init_hasher)),
            entry_count: AtomicUsize::new(0),
            main_pool: RwLock::new(pool),
            update_round: AtomicUsize::new(0),
            read_count: AtomicUsize::new(0),
        }
    }

    pub fn push_entropy(&self, t1: u64, t2: u64, t3: u64, t4: u64) {
        let now = std::time::Instant::now();
        let entry_count = self.entry_count.load(Ordering::Acquire);
        let mut entry = self
            .entry
            .lock()
            .unwrap()
            .tap_mut(|e| e.update(&entry_count.to_le_bytes()))
            .tap_mut(|e| e.update(&t1.to_le_bytes()))
            .tap_mut(|e| e.update(&t2.to_le_bytes()))
            .tap_mut(|e| e.update(&t3.to_le_bytes()))
            .tap_mut(|e| e.update(&t4.to_le_bytes()))
            .tap_mut(|e| e.update(&now.elapsed().as_nanos().to_le_bytes()));

        let randomness = if (entry_count + 1) % 32 == 0 {
            let entry = std::mem::replace(&mut *entry, Shake256::default().tap_mut(init_hasher));
            entry.finalize_xof().into()
        } else {
            None
        };

        self.entry_count.fetch_add(1, Ordering::Release);

        if let Some(data) = randomness {
            self.maintain_pool(data);
        }
    }

    fn maintain_pool(&self, mut randomness: impl XofReader) {
        let mut new_pool = [0u8; POOL_SIZE];
        let (new_chunked_pool, _) = new_pool.as_chunks_mut::<CHUNK_SIZE>();

        let round_count = self.update_round.load(Ordering::Acquire);

        let mut pool_data = self.main_pool.write().unwrap();
        let (chunked_pool, _) = pool_data.as_chunks_mut::<CHUNK_SIZE>();

        for i in 0..CHUNK_COUNT {
            let j = (i + 7) % CHUNK_COUNT;
            let k = (i + 13) % CHUNK_COUNT;
            let _ = [0u8; blake3::KEY_LEN]
                .tap_mut(|b| randomness.read(b))
                .pipe(|ref key| blake3::Hasher::new_keyed(key))
                .update(&chunked_pool[j])
                .update(&chunked_pool[i])
                .update(&chunked_pool[k])
                .update(&round_count.to_be_bytes())
                .finalize_xof()
                .read(&mut new_chunked_pool[i]);
        }

        let _ = std::mem::replace(&mut *pool_data, new_pool);
        self.update_round.fetch_add(1, Ordering::Release);
    }

    pub fn get_random(&self) -> blake3::OutputReader {
        let read_count = self.read_count.fetch_add(1, Ordering::Relaxed);
        let pool = self.main_pool.read().unwrap();
        blake3::Hasher::new()
            .update(&read_count.to_le_bytes())
            .update(pool.as_slice())
            .finalize_xof()
    }
}
