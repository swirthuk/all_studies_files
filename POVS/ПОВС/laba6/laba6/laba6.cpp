#define STRICT
#define WIN32_LEAN_AND_MEAN
#define LSTRING 256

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

    if (!RegisterClass(&wc)) return -1;

    TCHAR szTitle[LSTRING];

    if (LoadString(hInstance, IDS_APP_TITLE, szTitle, LSTRING) == 0) return -1;

    int nWidth = GetSystemMetrics(SM_CXSCREEN) / 2;
    int nHeight = GetSystemMetrics(SM_CYSCREEN) / 2;

    HWND hWnd = CreateWindow(
        wc.lpszClassName, szTitle, WS_OVERLAPPEDWINDOW,
        (GetSystemMetrics(SM_CXSCREEN) - nWidth) / 2,
        (GetSystemMetrics(SM_CYSCREEN) - nHeight) / 2,
        nWidth, nHeight, NULL, NULL, hInstance, NULL);

    if (!hWnd) return -1;

    ShowWindow(hWnd, nCmdShow);

    MSG msg;
    while (GetMessage(&msg, NULL, 0, 0) > 0)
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
                HBRUSH hOldBrh = (HBRUSH)SetClassLongPtr(hWnd, GCLP_HBRBACKGROUND, (LONG_PTR)hBrh); // х, что меняем, на что
                DeleteObject(hOldBrh);
            }
        }

        return 0;
    }

    case WM_RBUTTONDOWN:
    {
        HINSTANCE hInst = (HINSTANCE)GetWindowLongPtr(hWnd, GWLP_HINSTANCE);
        HMENU hMenu = LoadMenu(hInst, MAKEINTRESOURCE(IDR_MENU1));

        if (!hMenu)
            return 0;

        HMENU hPopupMenu = GetSubMenu(hMenu, 0);

        if (hPopupMenu)
        {
            POINT pt;
            pt.x = (int)(short)LOWORD(lParam);
            pt.y = (int)(short)HIWORD(lParam);
            ClientToScreen(hWnd, &pt);
            TrackPopupMenu(hPopupMenu, TPM_CENTERALIGN | TPM_TOPALIGN | TPM_RIGHTBUTTON, pt.x, pt.y, 0, hWnd, NULL);
        }

        DestroyMenu(hMenu);

        return 0;
    }

    case WM_COMMAND:
    {
        UINT nId = LOWORD(wParam);
        HINSTANCE hInst = (HINSTANCE)GetWindowLongPtr(hWnd, GWLP_HINSTANCE);

        if (nId == IDM_BITMAP1)
        {
            HBITMAP hBMP = LoadBitmap(hInst, MAKEINTRESOURCE(IDB_BITMAP1));

            if (hBMP)
            {
                HBRUSH hBrh = CreatePatternBrush(hBMP);
                DeleteObject(hBMP);

                if (hBrh)
                {
                    HBRUSH hOldBrh = (HBRUSH)SetClassLongPtr(hWnd, GCLP_HBRBACKGROUND, (LONG_PTR)hBrh);

                    DeleteObject(hOldBrh);
                    InvalidateRect(hWnd, NULL, TRUE);
                }
            }
        }
        else if (nId == IDM_BITMAP2)
        {
            HBITMAP hBMP = LoadBitmap(hInst, MAKEINTRESOURCE(IDB_BITMAP2));

            if (hBMP)
            {
                HBRUSH hBrh = CreatePatternBrush(hBMP);
                DeleteObject(hBMP);

                if (hBrh)
                {
                    HBRUSH hOldBrh = (HBRUSH)SetClassLongPtr(hWnd, GCLP_HBRBACKGROUND, (LONG_PTR)hBrh);

                    DeleteObject(hOldBrh);
                    InvalidateRect(hWnd, NULL, TRUE);
                }
            }
        }
        else
        {
            HMENU hMenu = LoadMenu(hInst, MAKEINTRESOURCE(IDR_MENU1));
            HMENU hPopupMenu = GetSubMenu(hMenu, 0);
            TCHAR szText[LSTRING];

            if (hPopupMenu && GetMenuString(hPopupMenu, nId, szText, LSTRING, MF_BYCOMMAND) > 0)
                SetWindowText(hWnd, szText);

            DestroyMenu(hMenu);
        }

        return 0;
    }

    case WM_DESTROY:
    {
        PostQuitMessage(0);
        return 0;
    }
    }

    return DefWindowProc(hWnd, uMsg, wParam, lParam);
}