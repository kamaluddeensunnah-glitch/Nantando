cmake_minimum_required(VERSION 3.22.1)
project(nantando_core_bridge)

add_library(
    nantando_core
    SHARED
    native_core.cpp
)
