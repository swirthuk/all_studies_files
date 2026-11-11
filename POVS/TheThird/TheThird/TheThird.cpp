#define STRICT
#define WIN32_LEAN_AND_MEAN
#define M_WIDTH 3000
#define N_HEIGHT 2000
#define K_POINTS 500
#define RADIUS 50

#include <Windows.h>
#include <stdlib.h> // rand()
#include <windowsx.h>
#include "resource.h"

struct AppState {
    POINT points[K_POINTS];
};

LRESULT CALLBACK WndProc(HWND hWnd, UINT message, WPARAM wParam, LPARAM lParam);

int WINAPI WinMain(_In_ HINSTANCE hInstance, _In_opt_ HINSTANCE, _In_ LPSTR, _In_ int nCmdShow)
{
    LPCTSTR szClass = TEXT("Tester");

    WNDCLASS wndclass = {};
    wndclass.lpfnWndProc = WndProc;
    wndclass.hInstance = hInstance;
    wndclass.lpszClassName = szClass;
    wndclass.hbrBackground = (HBRUSH)(COLOR_WINDOW + 1);
    wndclass.lpszMenuName = MAKEINTRESOURCE(IDC_THETHIRD);

    if (!::RegisterClass(&wndclass)) {
        return -1;
    }

    AppState state = {};
    srand((unsigned int)GetTickCount64());

    for (int i = 0; i < K_POINTS; ++i) {
        state.points[i].x = rand() % M_WIDTH;
        state.points[i].y = rand() % N_HEIGHT;
    }

    int screenW = ::GetSystemMetrics(SM_CXSCREEN);
    int screenH = ::GetSystemMetrics(SM_CYSCREEN);
    int winW = screenW * 0.5;
    int winH = screenH * 0.5;

    HWND hWnd = ::CreateWindow(szClass, szClass,
        WS_OVERLAPPEDWINDOW | WS_HSCROLL | WS_VSCROLL,
        (screenW - winW) / 2, (screenH - winH) / 2, winW, winH,
        NULL, NULL, hInstance, 0);

    if (!hWnd) return -1;

    ::SetWindowLongPtr(hWnd, GWLP_USERDATA, (LONG_PTR)&state);
    ::ShowWindow(hWnd, nCmdShow);

    MSG msg;
    while (::GetMessage(&msg, NULL, 0, 0)) {
        ::DispatchMessage(&msg);
    }

    return 0;
}

LRESULT CALLBACK WndProc(HWND hWnd, UINT message, WPARAM wParam, LPARAM lParam)
{
    switch (message) {

    case WM_SIZE:
    {
        SCROLLINFO scrollinfo = {};
        scrollinfo.cbSize = sizeof(scrollinfo);
        scrollinfo.fMask = SIF_RANGE;

        int clientW = GET_X_LPARAM(lParam);
        int clientH = GET_Y_LPARAM(lParam);

        scrollinfo.nMax = (M_WIDTH > clientW) ? (M_WIDTH - clientW) : 0;
        ::SetScrollInfo(hWnd, SB_HORZ, &scrollinfo, TRUE);

        scrollinfo.nMax = (N_HEIGHT > clientH) ? (N_HEIGHT - clientH) : 0;
        ::SetScrollInfo(hWnd, SB_VERT, &scrollinfo, TRUE);

        ::InvalidateRect(hWnd, NULL, TRUE);
        return 0;
    }

    case WM_COMMAND:
    {
        switch (LOWORD(wParam)) {
        case IDM_EXIT:
            ::DestroyWindow(hWnd);
            break;

        case ID_VIEW_SQUARES:
        case ID_VIEW_CIRCLES:
        {
            HMENU hMenu = ::GetMenu(hWnd);
            int clickedItem = LOWORD(wParam);

            // Вычисляем "соседний" пункт меню
            int otherItem = (clickedItem == ID_VIEW_CIRCLES) ? ID_VIEW_SQUARES : ID_VIEW_CIRCLES;

            // Тот, на который кликнули — глушим. Соседний — включаем.
            ::EnableMenuItem(hMenu, clickedItem, MF_BYCOMMAND | MF_GRAYED);
            ::EnableMenuItem(hMenu, otherItem, MF_BYCOMMAND | MF_ENABLED);

            ::InvalidateRect(hWnd, NULL, TRUE);
            break;
        }
        }
        return 0;
    }

    case WM_KEYDOWN:
    {
        switch (wParam) {
        case VK_UP:    ::PostMessage(hWnd, WM_VSCROLL, SB_LINEUP, 0); break;
        case VK_DOWN:  ::PostMessage(hWnd, WM_VSCROLL, SB_LINEDOWN, 0); break;
        case VK_PRIOR: ::PostMessage(hWnd, WM_VSCROLL, SB_PAGEUP, 0); break;
        case VK_NEXT:  ::PostMessage(hWnd, WM_VSCROLL, SB_PAGEDOWN, 0); break;
        case VK_LEFT:  ::PostMessage(hWnd, WM_HSCROLL, SB_LINELEFT, 0); break;
        case VK_RIGHT: ::PostMessage(hWnd, WM_HSCROLL, SB_LINERIGHT, 0); break;
        case VK_HOME:  ::PostMessage(hWnd, WM_HSCROLL, SB_LEFT, 0); break;
        case VK_END:   ::PostMessage(hWnd, WM_HSCROLL, SB_RIGHT, 0); break;
        }
        break;
    }

    case WM_MOUSEWHEEL:
    {
        short zDelta = GET_WHEEL_DELTA_WPARAM(wParam);

        if (::GetKeyState(VK_SHIFT) < 0) {
            ::PostMessage(hWnd, WM_HSCROLL, (zDelta > 0) ? SB_LINELEFT : SB_LINERIGHT, 0);
        }
        else {
            ::PostMessage(hWnd, WM_VSCROLL, (zDelta > 0) ? SB_LINEUP : SB_LINEDOWN, 0);
        }
        return 0;
    }

    case WM_HSCROLL:
    {
        SCROLLINFO scrollinfo = {};
        scrollinfo.cbSize = sizeof(scrollinfo);
        scrollinfo.fMask = SIF_ALL;
        // Убрали ошибочный SetScrollInfo отсюда!
        ::GetScrollInfo(hWnd, SB_HORZ, &scrollinfo);

        int oldPos = scrollinfo.nPos;
        switch (LOWORD(wParam)) {
        case SB_LEFT:       scrollinfo.nPos = scrollinfo.nMin; break;
        case SB_RIGHT:      scrollinfo.nPos = scrollinfo.nMax; break;
        case SB_LINELEFT:   scrollinfo.nPos -= 20; break;
        case SB_LINERIGHT:  scrollinfo.nPos += 20; break;
        case SB_PAGELEFT:   scrollinfo.nPos -= 200; break;
        case SB_PAGERIGHT:  scrollinfo.nPos += 200; break;
        case SB_THUMBTRACK: scrollinfo.nPos = scrollinfo.nTrackPos; break;
        }

        scrollinfo.fMask = SIF_POS;
        ::SetScrollInfo(hWnd, SB_HORZ, &scrollinfo, TRUE);
        ::GetScrollInfo(hWnd, SB_HORZ, &scrollinfo);

        if (scrollinfo.nPos != oldPos) {
            ::ScrollWindow(hWnd, oldPos - scrollinfo.nPos, 0, NULL, NULL);
        }
        return 0;
    }

    case WM_VSCROLL:
    {
        SCROLLINFO scrollinfo = {};
        scrollinfo.cbSize = sizeof(scrollinfo);
        scrollinfo.fMask = SIF_ALL;
        ::GetScrollInfo(hWnd, SB_VERT, &scrollinfo);

        int oldPos = scrollinfo.nPos;
        switch (LOWORD(wParam)) {
        case SB_TOP:        scrollinfo.nPos = scrollinfo.nMin; break;
        case SB_BOTTOM:     scrollinfo.nPos = scrollinfo.nMax; break;
        case SB_LINEUP:     scrollinfo.nPos -= 20; break;
        case SB_LINEDOWN:   scrollinfo.nPos += 20; break;
        case SB_PAGEUP:     scrollinfo.nPos -= 200; break;
        case SB_PAGEDOWN:   scrollinfo.nPos += 200; break;
        case SB_THUMBTRACK: scrollinfo.nPos = scrollinfo.nTrackPos; break;
        }

        scrollinfo.fMask = SIF_POS;
        ::SetScrollInfo(hWnd, SB_VERT, &scrollinfo, TRUE);
        ::GetScrollInfo(hWnd, SB_VERT, &scrollinfo);

        if (scrollinfo.nPos != oldPos) {
            ::ScrollWindow(hWnd, 0, oldPos - scrollinfo.nPos, NULL, NULL);
        }
        return 0;
    }

    case WM_PAINT:
    {
        PAINTSTRUCT paintstruct;
        HDC hDC = ::BeginPaint(hWnd, &paintstruct);

        AppState* pState = (AppState*)::GetWindowLongPtr(hWnd, GWLP_USERDATA);
        if (pState) {
            ::SetTextAlign(hDC, TA_CENTER);

            SCROLLINFO scrollinfo = {};
            scrollinfo.cbSize = sizeof(scrollinfo);
            scrollinfo.fMask = SIF_POS;
            ::GetScrollInfo(hWnd, SB_HORZ, &scrollinfo);
            int currentScrollX = scrollinfo.nPos;

            ::GetScrollInfo(hWnd, SB_VERT, &scrollinfo);
            int currentScrollY = scrollinfo.nPos;

            HMENU hMenu = ::GetMenu(hWnd);
            BOOL isCirclesActive = (::GetMenuState(hMenu, ID_VIEW_CIRCLES, MF_BYCOMMAND) & MF_GRAYED);

            HBRUSH hWhiteBrush = (HBRUSH)::GetStockObject(WHITE_BRUSH);
            HBRUSH oBrush = (HBRUSH)::SelectObject(hDC, hWhiteBrush);

            for (int i = 0; i < K_POINTS; ++i) {
                int cx = pState->points[i].x - currentScrollX;
                int cy = pState->points[i].y - currentScrollY;

                RECT rcShape = { cx - RADIUS, cy - RADIUS, cx + RADIUS, cy + RADIUS };
                RECT dummy;

                if (::IntersectRect(&dummy, &rcShape, &paintstruct.rcPaint)) {

                    if (isCirclesActive) {
                        ::Ellipse(hDC, rcShape.left, rcShape.top, rcShape.right, rcShape.bottom);
                    }
                    else {
                        ::Rectangle(hDC, rcShape.left, rcShape.top, rcShape.right, rcShape.bottom);
                    }

                    TCHAR szBuf[16];
                    int len = ::wsprintf(szBuf, TEXT("%d"), i + 1);
                    ::TextOut(hDC, cx, cy, szBuf, len);
                }
            }

            ::SelectObject(hDC, oBrush);
        }

        ::EndPaint(hWnd, &paintstruct);
        return 0;
    }

    case WM_DESTROY:
        ::PostQuitMessage(0);
        return 0;
    }

    return ::DefWindowProc(hWnd, message, wParam, lParam);
}