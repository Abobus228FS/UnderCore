#include "under_verse_core_Logger.h"

#ifdef _WIN32
    #include <conio.h>
    short readKeyNative() {
        return _getwch();
    }
#else
    #include <termios.h>
    #include <unistd.h>
    short readKeyNative() {
        struct termios oldt, newt;
        tcgetattr(STDIN_FILENO, &oldt);
        newt = oldt;
        newt.c_lflag &= ~(ICANON | ECHO);
        tcsetattr(STDIN_FILENO, TCSANOW, &newt);

        unsigned char c = 0;
        ssize_t res = read(STDIN_FILENO, &c, 1);
        short result = -1;

        if (res == 1) {
            result = c;
            if (c >= 192 && c <= 223) {
                unsigned char c2 = 0;
                if (read(STDIN_FILENO, &c2, 1) == 1) {
                    result = ((c & 0x1F) << 6) | (c2 & 0x3F);
                }
            }
        }

        tcsetattr(STDIN_FILENO, TCSANOW, &oldt);
        return result;
    }

#endif

JNIEXPORT jchar JNICALL Java_under_verse_core_Logger_read(JNIEnv *env, jobject obj) {
    return readKeyNative();
}
