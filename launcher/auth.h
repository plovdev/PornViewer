#pragma once
#include <cstdint>

extern "C"
__attribute__((visibility("default"))) int32_t requestInput(uint16_t* outputText, int32_t outputTextSize);