cmake_minimum_required(VERSION 3.16)
project(undercore CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

find_package(JNI REQUIRED)

file(GLOB_RECURSE SOURCES CONFIGURE_DEPENDS "src/main/cpp/*.cpp")
add_library(undercore SHARED ${SOURCES})

target_include_directories(undercore PRIVATE ${JNI_INCLUDE_DIRS})

set_target_properties(undercore PROPERTIES
    LIBRARY_OUTPUT_DIRECTORY "${CMAKE_BINARY_DIR}/../classes/native"
)

