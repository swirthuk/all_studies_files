#define  STRICT
#define  WIN32_LEAN_AND_MEAN
#define TIMER_ID 1
#define TIMER_INTERVAL 250 //мс
#define ROTATION_STEP 300
#define FONT_SIZE_STEP 4
#define MIN_FONT_SIZE 8

#include <windows.h>
#include <tchar.h>
#include "Resource.h"

struct AppState
{
    LOGFONT font;
    HFONT hFont;
    HMENU hMenu;
};

LRESULT CALLBACK WndProc(HWND hWnd, UINT message, WPARAM wParam, LPARAM lParam);

BOOL IsRotationRunning(HMENU hMenu)
{
    UINT menuState = GetMenuState(hMenu, IDM_STOP, MF_BYCOMMAND);

    if (menuState == (UINT)-1)
    {
        return FALSE;
    }

    return (menuState & MF_GRAYED) == 0;
}

BOOL UpdateAppFont(AppState* state)
{
    HFONT newFont = CreateFontIndirect(&state->font);

    if (newFont == nullptr)
    {
        return FALSE;
    }

    HFONT oldFont = state->hFont;
    state->hFont = newFont;

    if (oldFont != nullptr)
    {
        DeleteObject(oldFont);
    }

    return 1;
}

int WINAPI WinMain(HINSTANCE hInstance, HINSTANCE hPrevInstance, LPSTR lpCmdLine, int nCmdShow)
{
    WNDCLASS wc = {};

    wc.lpfnWndProc = WndProc;
    wc.hInstance = hInstance;
    wc.hbrBackground = (HBRUSH)(COLOR_WINDOW + 1);
    wc.lpszMenuName = MAKEINTRESOURCE(IDC_THEFIFTH);
    wc.lpszClassName = _T("TheFifthClass");

    if (!RegisterClass(&wc))
    {
        return 0;
    }

    AppState state = {};

    state.font.lfHeight = 40;
    state.font.lfWeight = FW_BOLD;
    state.font.lfCharSet = RUSSIAN_CHARSET;

    lstrcpy(state.font.lfFaceName, _T("Times New Roman"));

    int screenWidth = GetSystemMetrics(SM_CXSCREEN);
    int screenHeight = GetSystemMetrics(SM_CYSCREEN);

    int windowWidth = screenWidth * 0.5;
    int windowHeight = screenHeight * 0.5;

    int windowX = (screenWidth - windowWidth) / 2;
    int windowY = (screenHeight - windowHeight) / 2;

    HWND hWnd = CreateWindow(wc.lpszClassName, _T("Rotation"), WS_OVERLAPPEDWINDOW, // L"Rotation"
        windowX, windowY, windowWidth, windowHeight, nullptr, nullptr, hInstance, &state);

    if (hWnd == nullptr)
    {
        return 0;
    }

    ShowWindow(hWnd, nCmdShow);

    MSG msg;
    int messageResult;

    while ((messageResult = GetMessage(&msg, nullptr, 0, 0)) > 0)
    {
        DispatchMessage(&msg);
    }

    if (messageResult == -1)
    {
        return 0;
    }

    return 0;
}

LRESULT CALLBACK WndProc(HWND hWnd, UINT msg, WPARAM wParam, LPARAM lParam)
{
    AppState* state = (AppState*)GetWindowLongPtr(hWnd, GWLP_USERDATA);

    switch (msg)
    {
    case WM_CREATE:
    {
        CREATESTRUCT* createStruct = (CREATESTRUCT*)lParam;
        state = (AppState*)createStruct->lpCreateParams;

        if (state == nullptr) return -1;

        SetWindowLongPtr(hWnd, GWLP_USERDATA, (LONG_PTR)state);

        state->hMenu = GetMenu(hWnd);

        if (state->hMenu == nullptr) return -1;

        if (!UpdateAppFont(state)) return -1;

        EnableMenuItem(state->hMenu, ID_START, MF_BYCOMMAND | MF_ENABLED);
        EnableMenuItem(state->hMenu, IDM_STOP, MF_BYCOMMAND | MF_GRAYED);

        //DrawMenuBar(hWnd);

        return 0;
    }

    case WM_COMMAND:
    {
        if (state == nullptr) return 0;

        switch (LOWORD(wParam))
        {
        case ID_START:
        {
            if (!IsRotationRunning(state->hMenu))
            {
                if (SetTimer(hWnd, TIMER_ID, TIMER_INTERVAL, nullptr) != 0)
                {
                    EnableMenuItem(state->hMenu, ID_START, MF_BYCOMMAND | MF_GRAYED);
                    EnableMenuItem(state->hMenu, IDM_STOP, MF_BYCOMMAND | MF_ENABLED);
                }
            }

            return 0;
        }

        case IDM_STOP:
        {
            if (IsRotationRunning(state->hMenu))
            {
                KillTimer(hWnd, TIMER_ID);
                EnableMenuItem(state->hMenu, ID_START, MF_BYCOMMAND | MF_ENABLED);
                EnableMenuItem(state->hMenu, IDM_STOP, MF_BYCOMMAND | MF_GRAYED);
            }

            return 0;
        }

        case IDM_EXIT:
        {
            DestroyWindow(hWnd);
            return 0;
        }
        }

        break;
    }

    case WM_TIMER:
    {
        if (state == nullptr || !IsRotationRunning(state->hMenu) || wParam != TIMER_ID) return 0;

        LONG oldEscapement = state->font.lfEscapement;
        LONG oldOrientation = state->font.lfOrientation;

        state->font.lfEscapement += ROTATION_STEP;
        state->font.lfEscapement %= 3600;
        state->font.lfOrientation = state->font.lfEscapement;
        if (UpdateAppFont(state)) InvalidateRect(hWnd, nullptr, TRUE);

        else
        {
            state->font.lfEscapement = oldEscapement;
            state->font.lfOrientation = oldOrientation;
        }
        return 0;
    }

    case WM_LBUTTONUP:
    {
        if (state == nullptr) return 0;

        LONG oldHeight = state->font.lfHeight;
        state->font.lfHeight += FONT_SIZE_STEP;
        if (UpdateAppFont(state)) InvalidateRect(hWnd, nullptr, TRUE);
        else state->font.lfHeight = oldHeight;

        return 0;
    }

    case WM_RBUTTONUP:
    {
        if (state == nullptr) return 0;
        if (state->font.lfHeight > MIN_FONT_SIZE)
        {
            LONG oldHeight = state->font.lfHeight;
            state->font.lfHeight -= FONT_SIZE_STEP;

            if (state->font.lfHeight < MIN_FONT_SIZE) state->font.lfHeight = MIN_FONT_SIZE;

            if (UpdateAppFont(state)) InvalidateRect(hWnd, nullptr, TRUE);

            else state->font.lfHeight = oldHeight;
        }

        return 0;
    }

    case WM_PAINT:
    {
        RECT rect;
        GetClientRect(hWnd, &rect);

        PAINTSTRUCT ps;
        HDC hdc = BeginPaint(hWnd, &ps);

        if (state != nullptr && state->hFont != nullptr)
        {
            SetTextAlign(hdc, TA_CENTER | TA_BASELINE);
            HFONT oldFont = (HFONT)SelectObject(hdc, state->hFont);

            if (oldFont != nullptr && oldFont != (HFONT)HGDI_ERROR)
            {
                const TCHAR text[] = _T("Hot cheburek");
                TextOut(hdc, rect.right / 2, rect.bottom / 2, text, lstrlen(text));
                SelectObject(hdc, oldFont);
            }
        }

        EndPaint(hWnd, &ps);

        return 0;
    }

    case WM_DESTROY:
    {
        if (state != nullptr && IsRotationRunning(state->hMenu)) KillTimer(hWnd, TIMER_ID);

        if (state != nullptr && state->hFont != nullptr)
        {
            DeleteObject(state->hFont);
            state->hFont = nullptr;
        }

        PostQuitMessage(0);

        return 0;
    }
    }

    return DefWindowProc(hWnd, msg, wParam, lParam);
}
