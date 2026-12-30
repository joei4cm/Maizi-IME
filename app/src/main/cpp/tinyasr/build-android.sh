#!/usr/bin/env bash
# Rebuild the arm64 TinyASR JNI library that ships in jniLibs.
# CI has no Rust toolchain, so the .so is committed.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../../../../.." && pwd)"
SRC="${TINYASR_SRC:-/tmp/tinyasr-src/tinyasr}"
NDK="${ANDROID_NDK_HOME:-${ANDROID_HOME:-$HOME/Library/Android/sdk}/ndk/28.0.13004108}"
API=23
ABI=arm64-v8a
TARGET=aarch64-linux-android

if [[ ! -f "$SRC/Cargo.toml" ]]; then
  echo "TinyASR source not found at $SRC" >&2
  exit 1
fi

PREBUILT=""
for host in darwin-aarch64 darwin-x86_64 linux-x86_64; do
  if [[ -d "$NDK/toolchains/llvm/prebuilt/$host" ]]; then
    PREBUILT="$NDK/toolchains/llvm/prebuilt/$host"
    break
  fi
done
if [[ -z "$PREBUILT" ]]; then
  echo "NDK LLVM prebuilt not found under $NDK" >&2
  exit 1
fi

export PATH="$PREBUILT/bin:$PATH"
CLANG="$PREBUILT/bin/aarch64-linux-android${API}-clang"
export CC_aarch64_linux_android="$CLANG"
export AR_aarch64_linux_android="$PREBUILT/bin/llvm-ar"
export CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER="$CLANG"

rustup target add "$TARGET" >/dev/null
(
  cd "$SRC"
  cargo build --release --features c-api --target "$TARGET"
)

OUT="$ROOT/app/src/main/jniLibs/$ABI"
mkdir -p "$OUT"
"$CLANG" -shared -fPIC -O2 \
  -Wl,-z,max-page-size=16384 \
  -I"$ROOT/app/src/main/cpp/tinyasr" \
  "$ROOT/app/src/main/cpp/tinyasr/tinyasr_jni.c" \
  "$SRC/target/$TARGET/release/libtinyasr.a" \
  -llog -ldl -lm \
  -o "$OUT/libtinyasr_jni.so"

"$PREBUILT/bin/llvm-strip" --strip-unneeded "$OUT/libtinyasr_jni.so"

echo "wrote $OUT/libtinyasr_jni.so"
ls -l "$OUT/libtinyasr_jni.so"
