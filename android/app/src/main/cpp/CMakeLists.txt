cmake_minimum_required(VERSION 3.22.1)
project("goose_jni_bridge")

add_library(goose_jni_bridge SHARED goose_jni_bridge.c)

# Link against the Rust shared library
find_library(goose_core goose_core PATHS ${CMAKE_SOURCE_DIR}/../jniLibs/${ANDROID_ABI} NO_DEFAULT_PATH)
target_link_libraries(goose_jni_bridge ${goose_core} log)
