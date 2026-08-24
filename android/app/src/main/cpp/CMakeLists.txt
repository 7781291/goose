cmake_minimum_required(VERSION 3.22.1)
project("goose_jni_bridge")

add_library(goose_jni_bridge SHARED goose_jni_bridge.c)

# Import the Rust shared library from jniLibs
add_library(goose_core SHARED IMPORTED)
set_target_properties(goose_core PROPERTIES
    IMPORTED_LOCATION ${CMAKE_SOURCE_DIR}/../jniLibs/${ANDROID_ABI}/libgoose_core.so
)
target_link_libraries(goose_jni_bridge goose_core log)
