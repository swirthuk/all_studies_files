#define STRICT
#define WIN32_LEAN_AND_MEAN

#define WIDTH 0.7
#define HEIGHT 0.7
#define BUTTON_INDENT 0
#define BUTTON_COUNT 100
#define BUTTON_HEIGHT 25
#define BUTTON_WIDTH 140
#define RADIO_WIDTH 160
#define FIRST_BUTTON_ID 1000
#define INITIAL_ROW 1

#include <Windows.h>
#include "resource.h"

LRESULT CALLBACK WndProc(HWND hWnd, UINT message, WPARAM wParam, LPARAM lParam);

int WINAPI WinMain(HINSTANCE hInstance, HINSTANCE, LPSTR, int nCmdShow)
{
    LPCTSTR szClass = TEXT("DiskTester32");

    WNDCLASS wc = {};
    wc.lpfnWndProc = WndProc;
    wc.hInstance = hInstance;
    wc.lpszClassName = szClass;
    wc.hbrBackground = (HBRUSH)(COLOR_WINDOW + 1);
    wc.lpszMenuName = MAKEINTRESOURCE(IDR_MENU1);

    if (!RegisterClass(&wc))
    {
        return -1;
    }

    int screenW = GetSystemMetrics(SM_CXSCREEN);
    int screenH = GetSystemMetrics(SM_CYSCREEN);

    int winW = int(screenW * WIDTH);
    int winH = int(screenH * HEIGHT);

    HWND hWnd = CreateWindow(szClass, szClass, WS_OVERLAPPEDWINDOW | WS_VSCROLL,
        (screenW - winW) / 2, (screenH - winH) / 2, winW, winH,
        NULL, NULL, hInstance, NULL);

    if (!hWnd)
    {
        return -1;
    }

    ShowWindow(hWnd, nCmdShow);

    MSG msg;

    while (GetMessage(&msg, NULL, 0, 0))
    {
        DispatchMessage(&msg);
    }

    return 0;
}

LRESULT CALLBACK WndProc(HWND hWnd, UINT message, WPARAM wParam, LPARAM lParam)
{
    switch (message)
    {
    case WM_CREATE:
    {
        // if (INITIAL_ROW < 1 || INITIAL_ROW > BUTTON_COUNT) return -1;
        TCHAR buff[32];

        for (int i = 0; i < BUTTON_COUNT; i++)
        {
            int buttonId = FIRST_BUTTON_ID + i * 2;
            int y = BUTTON_INDENT + (BUTTON_HEIGHT + BUTTON_INDENT) * i;

            wsprintf(buff, TEXT("Button%d"), i + 1);

            if (!CreateWindow(TEXT("BUTTON"), buff, WS_CHILD | WS_VISIBLE | BS_PUSHBUTTON,
                BUTTON_INDENT, y, BUTTON_WIDTH, BUTTON_HEIGHT, hWnd,
                (HMENU)(INT_PTR)buttonId, GetModuleHandle(NULL), NULL))
            {
                return -1;
            }

            wsprintf(buff, TEXT("RadioButton%d"), i + 1);

            if (!CreateWindow(TEXT("BUTTON"), buff, WS_CHILD | WS_VISIBLE | BS_RADIOBUTTON,
                BUTTON_WIDTH + 20, y, RADIO_WIDTH, BUTTON_HEIGHT, hWnd,
                (HMENU)(INT_PTR)(buttonId + 1), GetModuleHandle(NULL), NULL))
            {
                return -1;
            }
        }

        int initialButtonId = FIRST_BUTTON_ID + (INITIAL_ROW - 1) * 2;

        SendDlgItemMessage(hWnd, initialButtonId, BM_SETSTATE, TRUE, 0);
        SendDlgItemMessage(hWnd, initialButtonId + 1, BM_SETCHECK, BST_CHECKED, 0);

        return 0;
    }

    case WM_SIZE:
    {
        SCROLLINFO scrollinfo = {};
        scrollinfo.cbSize = sizeof(scrollinfo);
        scrollinfo.fMask = SIF_RANGE;

        int clientH = HIWORD(lParam);
        int contentHeight = BUTTON_COUNT * (BUTTON_HEIGHT + BUTTON_INDENT) - BUTTON_INDENT;

        scrollinfo.nMin = 0;
        scrollinfo.nMax = contentHeight - clientH;

        SetScrollInfo(hWnd, SB_VERT, &scrollinfo, TRUE);
        InvalidateRect(hWnd, NULL, TRUE);

        return 0;
    }

    case WM_COMMAND:
    {
        int id = LOWORD(wParam);

        if (id == IDM_EXIT && lParam == 0)
        {
            DestroyWindow(hWnd);
            return 0;
        }

        if (HIWORD(wParam) == BN_CLICKED && lParam != 0)
        {
            int firstId = FIRST_BUTTON_ID;
            int lastId = FIRST_BUTTON_ID + BUTTON_COUNT * 2;

            if (id < firstId || id >= lastId)
            {
                return 0;
            }

            int oldButtonId = FIRST_BUTTON_ID;

            for (int i = 0; i < BUTTON_COUNT; i++)
            {
                int buttonId = FIRST_BUTTON_ID + i * 2;

                if (SendDlgItemMessage(hWnd, buttonId + 1, BM_GETCHECK, 0, 0) == BST_CHECKED)
                {
                    oldButtonId = buttonId;
                    break;
                }
            }

            int buttonId = firstId + (id - firstId) ;

            SendDlgItemMessage(hWnd, oldButtonId, BM_SETSTATE, FALSE, 0);
            SendDlgItemMessage(hWnd, oldButtonId + 1, BM_SETCHECK, BST_UNCHECKED, 0);

            SendDlgItemMessage(hWnd, buttonId, BM_SETSTATE, TRUE, 0);
            SendDlgItemMessage(hWnd, buttonId + 1, BM_SETCHECK, BST_CHECKED, 0);
        }

        return 0;
    }

    case WM_VSCROLL:
    {
        SCROLLINFO scrollinfo = {};
        scrollinfo.cbSize = sizeof(scrollinfo);
        scrollinfo.fMask = SIF_ALL;
        GetScrollInfo(hWnd, SB_VERT, &scrollinfo);

        int oldPos = scrollinfo.nPos;

        switch (LOWORD(wParam))
        {
        case SB_TOP:
            scrollinfo.nPos = scrollinfo.nMin;
            break;

        case SB_BOTTOM:
            scrollinfo.nPos = scrollinfo.nMax;
            break;

        case SB_LINEUP:
            scrollinfo.nPos -= BUTTON_HEIGHT + BUTTON_INDENT;
            break;

        case SB_LINEDOWN:
            scrollinfo.nPos += BUTTON_HEIGHT + BUTTON_INDENT;
            break;

        case SB_PAGEUP:
            scrollinfo.nPos -= scrollinfo.nPage;
            break;

        case SB_PAGEDOWN:
            scrollinfo.nPos += scrollinfo.nPage;
            break;

        case SB_THUMBTRACK:
        case SB_THUMBPOSITION:
            scrollinfo.nPos = scrollinfo.nTrackPos;
            break;
        }

        scrollinfo.fMask = SIF_POS;

        SetScrollInfo(hWnd, SB_VERT, &scrollinfo, TRUE);
        GetScrollInfo(hWnd, SB_VERT, &scrollinfo);

        if (scrollinfo.nPos != oldPos)
        {
            ScrollWindowEx(hWnd, 0, oldPos - scrollinfo.nPos, NULL, NULL, NULL, NULL, SW_SCROLLCHILDREN | SW_INVALIDATE);
        }

        return 0;
    }

    case WM_DESTROY:
        PostQuitMessage(0);
        return 0;
    }

    return DefWindowProc(hWnd, message, wParam, lParam);
}
