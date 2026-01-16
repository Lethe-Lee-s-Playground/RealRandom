uniffi::include_scaffolding!("realrandom");

mod entrophy_pool;
use std::io::Read;

pub use entrophy_pool::*;

pub fn push_entrophy(t1: u64, t2: u64, t3: u64, t4: u64) {
    ENTROPHY_POOL.push_entropy(t1, t2, t3, t4);
}

pub fn get_random_u64() -> u64 {
    let mut data = [0u8; 8];
    let _ = ENTROPHY_POOL.get_random().read_exact(&mut data);
    u64::from_le_bytes(data)
}
