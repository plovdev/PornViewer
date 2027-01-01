#pragma once
#include <cstdint>

extern "C"
/*
Return codes:
-3: unknown error;
-2: bad button pressed;
-1: illegal args;
 0: success
*/
__attribute__((visibility("default"))) int32_t requestInput(uint8_t** outputText, int32_t* outputTextSize);