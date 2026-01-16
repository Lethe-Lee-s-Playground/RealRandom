#!/bin/bash
set -e

export CC_aarch64_linux_android="/home/lethe/Android/Sdk/ndk/29.0.13846066/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android24-clang"
# export AR_aarch64_linux_android="/home/lethe/Android/Sdk/ndk/29.0.13846066/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android24-clang"
export AR_aarch64_linux_android="/home/lethe/Android/Sdk/ndk/29.0.13846066/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-ar"


cargo build --release --lib \
    --target x86_64-linux-android \
    --target i686-linux-android \
    --target armv7-linux-androideabi \
    --target aarch64-linux-android

echo
echo "Generated libraries:"
for binary in target/*/*/librealrandom.so; do file $binary; done
echo

export JNILIB="./app/src/main/jniLibs"

mkdir -p ${JNILIB}/arm64-v8a/ && \
  cp target/aarch64-linux-android/release/librealrandom.so ${JNILIB}/arm64-v8a/libuniffi_realrandom.so && \
  mkdir -p ${JNILIB}/armeabi-v7a/ && \
  cp target/armv7-linux-androideabi/release/librealrandom.so ${JNILIB}/armeabi-v7a/libuniffi_realrandom.so && \
  mkdir -p ${JNILIB}/x86/ && \
  cp target/i686-linux-android/release/librealrandom.so ${JNILIB}/x86/libuniffi_realrandom.so && \
  mkdir -p ${JNILIB}/x86_64/ && \
  cp target/x86_64-linux-android/release/librealrandom.so ${JNILIB}/x86_64/libuniffi_realrandom.so


cargo run --features=uniffi/cli \
    --bin uniffi-bindgen \
    generate src/realrandom.udl \
    --language kotlin --no-format

echo
echo "Generated kotlin bindings:"
file ./app/src/main/java/uniffi/realrandom/RealRandom.kt
echo
mkdir -p ./app/src/main/java/uniffi/realrandom

cp ./src/uniffi/realrandom/realrandom.kt ./app/src/main/java/uniffi/realrandom/RealRandom.kt

echo "Success"
