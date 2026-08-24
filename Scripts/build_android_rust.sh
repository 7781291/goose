#!/usr/bin/env bash
set -euo pipefail

# ---------------------------------------------------------------------------
# build_android_rust.sh
#
# Cross-compile the Goose Rust core library (libgoose_core.so) for Android
# using cargo-ndk.  Modeled on the companion build_ios_rust.sh.
# ---------------------------------------------------------------------------

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APP_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
CORE_DIR="$APP_DIR/Rust/core"
JNILIBS_DIR="$APP_DIR/android/app/src/main/jniLibs"

# ---- Skip flag ------------------------------------------------------------

if [[ "${GOOSE_SKIP_RUST_CORE_BUILD:-0}" == "1" ]]; then
  echo "Skipping Goose Rust core build because GOOSE_SKIP_RUST_CORE_BUILD=1"
  exit 0
fi

# ---- Profile (debug / release) --------------------------------------------

CONFIGURATION="${CONFIGURATION:-Debug}"

if [[ "${GOOSE_RUST_RELEASE:-0}" == "1" ]]; then
  CARGO_RELEASE=1
  CARGO_PROFILE_DIR="release"
else
  case "$CONFIGURATION" in
    Release|Profile)
      CARGO_RELEASE=1
      CARGO_PROFILE_DIR="release"
      ;;
    *)
      CARGO_RELEASE=0
      CARGO_PROFILE_DIR="debug"
      ;;
  esac
fi

# ---- Minimum Android API level --------------------------------------------

ANDROID_MIN_SDK_VERSION="${ANDROID_MIN_SDK_VERSION:-26}"

# ---- ABI targets ----------------------------------------------------------

declare -A TARGETS=(
  ["arm64-v8a"]="aarch64-linux-android"
  ["armeabi-v7a"]="armv7-linux-androideabi"
  ["x86_64"]="x86_64-linux-android"
)

# ---- Incremental build detection ------------------------------------------
# Skip the build when every output .so file is newer than all source inputs.

ALL_OUTPUTS_EXIST=1
for ABI in "${!TARGETS[@]}"; do
  SO_FILE="$JNILIBS_DIR/$ABI/libgoose_core.so"
  if [[ ! -f "$SO_FILE" ]]; then
    ALL_OUTPUTS_EXIST=0
    break
  fi
done

if [[ "$ALL_OUTPUTS_EXIST" == "1" ]]; then
  # Find any source file newer than the oldest .so output.
  OLDEST_SO=""
  for ABI in "${!TARGETS[@]}"; do
    SO_FILE="$JNILIBS_DIR/$ABI/libgoose_core.so"
    if [[ -z "$OLDEST_SO" ]]; then
      OLDEST_SO="$SO_FILE"
    elif [[ "$SO_FILE" -ot "$OLDEST_SO" ]]; then
      OLDEST_SO="$SO_FILE"
    fi
  done

  NEWER_INPUT="$(
    find \
      "$CORE_DIR/Cargo.toml" \
      "$CORE_DIR/Cargo.lock" \
      "$CORE_DIR/include" \
      "$CORE_DIR/src" \
      -newer "$OLDEST_SO" \
      -print \
      -quit
  )"

  if [[ -z "$NEWER_INPUT" ]]; then
    echo "Goose Rust Android libraries already current for all ABIs ($CARGO_PROFILE_DIR)"
    exit 0
  fi
fi

# ---- Build target directory -----------------------------------------------

export CARGO_TARGET_DIR="${CARGO_TARGET_DIR:-$APP_DIR/build/rust-target/goose-core}"

# ---- Build each ABI target ------------------------------------------------

echo "Building Goose Rust core for Android (profile=$CARGO_PROFILE_DIR, minSdk=$ANDROID_MIN_SDK_VERSION)"

for ABI in "${!TARGETS[@]}"; do
  RUST_TARGET="${TARGETS[$ABI]}"
  OUTPUT_DIR="$JNILIBS_DIR/$ABI"
  mkdir -p "$OUTPUT_DIR"

  echo "  [$ABI] target=$RUST_TARGET ..."

  ndk_args=(
    --target "$RUST_TARGET"
    --platform "$ANDROID_MIN_SDK_VERSION"
    --manifest-path "$CORE_DIR/Cargo.toml"
    --output-dir "$OUTPUT_DIR"
  )

  cargo_args=(
    build
    --lib
  )
  if [[ "$CARGO_RELEASE" == "1" ]]; then
    cargo_args+=(--release)
  fi

  cargo ndk "${ndk_args[@]}" -- "${cargo_args[@]}"

  echo "  [$ABI] done -> $OUTPUT_DIR/libgoose_core.so"
done

echo "Built Goose Rust Android libraries for all ABIs ($CARGO_PROFILE_DIR) under $JNILIBS_DIR"
