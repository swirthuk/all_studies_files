
#define STRICT
#define WIN32_LEAN_AND_MEAN

#include <Windows.h>
#include "resource.h"

LRESULT CALLBACK WindowProc(HWND hWnd, UINT uMsg, WPARAM wParam, LPARAM lParam);

int WINAPI WinMain(HINSTANCE hInstance, HINSTANCE, LPSTR, int nCmdShow)
{
    WNDCLASS wc = {};
    wc.lpfnWndProc = WindowProc;
    wc.hInstance = hInstance;
    wc.lpszClassName = TEXT("LABA6_CLASS");
    wc.hbrBackground = (HBRUSH)(COLOR_WINDOW + 1);

    if (!RegisterClass(&wc))
        return -1;

    TCHAR szTitle[256];

    if (LoadString(hInstance, IDS_TITLE_FIRST, szTitle, ARRAYSIZE(szTitle)) == 0)
        return -1;

    int nWidth = GetSystemMetrics(SM_CXSCREEN) / 2;
    int nHeight = GetSystemMetrics(SM_CYSCREEN) / 2;

    HWND hWnd = CreateWindow(
        wc.lpszClassName, szTitle, WS_OVERLAPPEDWINDOW,
        (GetSystemMetrics(SM_CXSCREEN) - nWidth) / 2,
        (GetSystemMetrics(SM_CYSCREEN) - nHeight) / 2,
        nWidth, nHeight, NULL, NULL, hInstance, NULL);

    if (!hWnd)
        return -1;

    ShowWindow(hWnd, nCmdShow);

    MSG msg = {};
    int result;

    while ((result = GetMessage(&msg, NULL, 0, 0)) > 0)
    {
        DispatchMessage(&msg);
    }

    return 0;
}

LRESULT CALLBACK WindowProc(HWND hWnd, UINT uMsg, WPARAM wParam, LPARAM lParam)
{
    switch (uMsg)
    {
    case WM_CREATE:
    {
        HINSTANCE hInst = ((LPCREATESTRUCT)lParam)->hInstance;

        HBITMAP hBMP = LoadBitmap(hInst, MAKEINTRESOURCE(IDB_BITMAP1));

        if (hBMP)
        {
            HBRUSH hBrh = CreatePatternBrush(hBMP);
            DeleteObject(hBMP);

            if (hBrh)
            {
                HBRUSH hOldBrh = (HBRUSH)SetClassLongPtr(
                    hWnd, GCLP_HBRBACKGROUND, (LONG_PTR)hBrh);

                if (hOldBrh && hOldBrh != (HBRUSH)(COLOR_WINDOW + 1))
                    DeleteObject(hOldBrh);
            }
        }

        return 0;
    }

    case WM_RBUTTONDOWN:
    {
        HINSTANCE hInst = (HINSTANCE)GetWindowLongPtr(hWnd, GWLP_HINSTANCE);
        HMENU hMenu = CreatePopupMenu();

        if (!hMenu)
            return 0;

        TCHAR szText[256];

        for (UINT id = IDS_TITLE_FIRST; id <= IDS_TITLE_LAST; ++id)
        {
            if (LoadString(hInst, id, szText, ARRAYSIZE(szText)) > 0)
            {
                AppendMenu(
                    hMenu, MF_STRING,
                    IDM_TITLE_BASE + (id - IDS_TITLE_FIRST), szText);
            }
        }

        AppendMenu(hMenu, MF_SEPARATOR, 0, NULL);

        if (LoadString(hInst, IDS_BITMAP1_NAME, szText, ARRAYSIZE(szText)) > 0)
            AppendMenu(hMenu, MF_STRING, IDM_BITMAP1, szText);

        if (LoadString(hInst, IDS_BITMAP2_NAME, szText, ARRAYSIZE(szText)) > 0)
            AppendMenu(hMenu, MF_STRING, IDM_BITMAP2, szText);

        POINT pt;
        pt.x = (int)(short)LOWORD(lParam);
        pt.y = (int)(short)HIWORD(lParam);

        ClientToScreen(hWnd, &pt);

        SetForegroundWindow(hWnd);

        TrackPopupMenu(
            hMenu, TPM_CENTERALIGN | TPM_TOPALIGN | TPM_RIGHTBUTTON,
            pt.x, pt.y, 0, hWnd, NULL);

        PostMessage(hWnd, WM_NULL, 0, 0);

        DestroyMenu(hMenu);

        return 0;
    }

    case WM_COMMAND:
    {
        UINT nId = LOWORD(wParam);
        HINSTANCE hInst = (HINSTANCE)GetWindowLongPtr(hWnd, GWLP_HINSTANCE);

        UINT nTitleCount = IDS_TITLE_LAST - IDS_TITLE_FIRST + 1;

        if (nId >= IDM_TITLE_BASE && nId < IDM_TITLE_BASE + nTitleCount)
        {
            TCHAR szText[256];

            UINT id = IDS_TITLE_FIRST + (nId - IDM_TITLE_BASE);

            if (LoadString(hInst, id, szText, ARRAYSIZE(szText)) > 0)
                SetWindowText(hWnd, szText);
        }
        else if (nId == IDM_BITMAP1 || nId == IDM_BITMAP2)
        {
            int bmpId = (nId == IDM_BITMAP1) ? IDB_BITMAP1 : IDB_BITMAP2;

            HBITMAP hBMP = LoadBitmap(hInst, MAKEINTRESOURCE(bmpId));

            if (hBMP)
            {
                HBRUSH hBrh = CreatePatternBrush(hBMP);
                DeleteObject(hBMP);

                if (hBrh)
                {
                    HBRUSH hOldBrh = (HBRUSH)SetClassLongPtr(
                        hWnd, GCLP_HBRBACKGROUND, (LONG_PTR)hBrh);

                    if (hOldBrh && hOldBrh != (HBRUSH)(COLOR_WINDOW + 1))
                        DeleteObject(hOldBrh);

                    InvalidateRect(hWnd, NULL, TRUE);
                }
            }
        }

        return 0;
    }

    case WM_DESTROY:
    {
        HBRUSH hBrh = (HBRUSH)SetClassLongPtr(
            hWnd, GCLP_HBRBACKGROUND, (LONG_PTR)(COLOR_WINDOW + 1));

        if (hBrh && hBrh != (HBRUSH)(COLOR_WINDOW + 1))
            DeleteObject(hBrh);

        PostQuitMessage(0);

        return 0;
    }
    }

    return DefWindowProc(hWnd, uMsg, wParam, lParam);
}
