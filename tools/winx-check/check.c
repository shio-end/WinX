// Minimal Win32 diagnostic workload with no filesystem, network or CRT dependencies.
#define WIN32_LEAN_AND_MEAN
#include <windows.h>
#include <mmsystem.h>

#ifdef _WIN64
#define TITLE "WinX  /  64-bit"
#else
#define TITLE "WinX  /  32-bit"
#endif

static HBRUSH bg, blue, mint, coral, yellow;
static HFONT heading, body;
static int mx = 360, my = 260, clicks;
static const char *action = "Tap or drag here";
static DWORD start;
static BYTE wave[44+1200] = {
    'R','I','F','F',0xd4,4,0,0,'W','A','V','E','f','m','t',' ',
    16,0,0,0,1,0,1,0,0x40,0x1f,0,0,0x40,0x1f,0,0,1,0,8,0,
    'd','a','t','a',0xb0,4,0,0
};

static void box(HDC dc, int x, int y, int w, int h, HBRUSH brush) {
    RECT area = {x, y, x+w, y+h};
    FillRect(dc, &area, brush);
}

static void label(HDC dc, int x, int y, const char *s) {
    TextOutA(dc, x, y, s, lstrlenA(s));
}

static LRESULT CALLBACK handle(HWND window, UINT msg, WPARAM key, LPARAM pos) {
    switch (msg) {
    case WM_CREATE:
        start = GetTickCount();
        SetTimer(window, 1, 16, NULL);
        return 0;
    case WM_TIMER: {
        RECT strip = {24, 111, 696, 154};
        InvalidateRect(window, &strip, FALSE);
        return 0;
    }
    case WM_LBUTTONDOWN:
    case WM_RBUTTONDOWN:
        clicks++;
        action = msg == WM_LBUTTONDOWN ? "Left click" : "Right click";
        SetCapture(window);
        PlaySoundA((LPCSTR)wave, NULL, SND_ASYNC | SND_MEMORY | SND_NODEFAULT);
        break;
    case WM_MOUSEMOVE:
        if (!(key & MK_LBUTTON)) return 0;
        action = "Drag";
        break;
    case WM_LBUTTONUP:
    case WM_RBUTTONUP:
        ReleaseCapture();
        return 0;
    case WM_PAINT: {
        PAINTSTRUCT paint;
        HDC dc = BeginPaint(window, &paint);
        FillRect(dc, &paint.rcPaint, bg);
        SetBkMode(dc, TRANSPARENT);
        SetTextColor(dc, RGB(237,246,255));
        SelectObject(dc, heading);
        label(dc, 28, 20, TITLE);
        SelectObject(dc, body);
        label(dc, 30, 71, "2D display     /     Touch     /     Audio");
        int x = ((GetTickCount() - start) % 4000) * 610 / 4000;
        box(dc, 24+x, 115, 62, 35, mint);
        box(dc, 24, 170, 216, 154, blue);
        box(dc, 252, 170, 216, 154, coral);
        box(dc, 480, 170, 216, 154, yellow);
        box(dc, mx-11, my-11, 22, 22, bg);
        box(dc, mx-6, my-6, 12, 12, mint);
        char text[112];
        wsprintfA(text, "%s   /   %d clicks   /   X %d   Y %d", action, clicks, mx, my);
        label(dc, 25, 351, text);
        EndPaint(window, &paint);
        return 0;
    }
    case WM_DESTROY:
        KillTimer(window, 1);
        PostQuitMessage(0);
        return 0;
    default:
        return DefWindowProcA(window, msg, key, pos);
    }
    mx = (short)LOWORD(pos);
    my = (short)HIWORD(pos);
    InvalidateRect(window, NULL, FALSE);
    return 0;
}

static HFONT font(int size, int weight) {
    return CreateFontA(-size,0,0,0,weight,0,0,0,DEFAULT_CHARSET,0,0,0,0,"Arial");
}

void entry(void) {
    for (int i = 0; i < 1200; i++) {
        int level = (1200-i) / 36;
        wave[44+i] = (BYTE)(128 + (i % 16 < 8 ? level : -level));
    }
    bg = CreateSolidBrush(RGB(16,28,48));
    blue = CreateSolidBrush(RGB(65,143,250));
    mint = CreateSolidBrush(RGB(129,249,213));
    coral = CreateSolidBrush(RGB(255,111,104));
    yellow = CreateSolidBrush(RGB(255,204,93));
    heading = font(36, FW_BOLD);
    body = font(22, FW_NORMAL);
    WNDCLASSA cls = {0};
    cls.hInstance = GetModuleHandleA(NULL);
    cls.lpfnWndProc = handle;
    cls.lpszClassName = "WinXCheck";
    cls.hCursor = LoadCursorA(NULL, IDC_ARROW);
    if (!RegisterClassA(&cls)) ExitProcess(1);
    DWORD style = WS_OVERLAPPED | WS_CAPTION | WS_SYSMENU;
    RECT r = {0,0,720,410};
    AdjustWindowRect(&r,style,FALSE);
    int w = r.right-r.left, h = r.bottom-r.top;
    HWND window = CreateWindowA(cls.lpszClassName, TITLE, style | WS_VISIBLE,
        (GetSystemMetrics(SM_CXSCREEN)-w)/2, (GetSystemMetrics(SM_CYSCREEN)-h)/2,
        w,h,NULL,NULL,cls.hInstance,NULL);
    if (!window) ExitProcess(2);
    MSG message;
    while (GetMessageA(&message,NULL,0,0) > 0) {
        TranslateMessage(&message);
        DispatchMessageA(&message);
    }
    ExitProcess(0);
}
