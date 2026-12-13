#define STRICT
#define WIN32_LEAN_AND_MEAN

#define BUTTON_COUNT 100
#define INITIAL_ROW 2
#define LEFT 20
#define TOP 20
#define ROW_H 30
#define ROW_STEP 40
#define ITEM_W 120
#define GAP 20

#include <Windows.h>
#include "Resource.h"

LRESULT CALLBACK WndProc(HWND hWnd, UINT message, WPARAM wParam, LPARAM lParam);

int WINAPI WinMain(HINSTANCE hInstance, HINSTANCE, LPSTR, int nCmdShow)
{
    LPCTSTR szClass = TEXT("WinApiButtons7");

    WNDCLASS wc = {};
    wc.lpfnWndProc = WndProc;
    wc.hInstance = hInstance;
    wc.lpszClassName = szClass;
    wc.hbrBackground = (HBRUSH)(COLOR_WINDOW + 1);

    if (!RegisterClass(&wc)) return -1;

    int screenW = GetSystemMetrics(SM_CXSCREEN);
    int screenH = GetSystemMetrics(SM_CYSCREEN);
    int width = screenW / 2, height = screenH / 2;
    int x = (screenW - width) / 2, y = (screenH - height) / 2;

    HWND hWnd = CreateWindow(szClass, TEXT("Batons"), WS_OVERLAPPEDWINDOW | WS_VSCROLL | WS_CLIPCHILDREN, x, y, width, height, NULL, NULL, hInstance, NULL);

    if (!hWnd) return -1;

    ShowWindow(hWnd, nCmdShow);

    MSG msg = {};
    while (GetMessage(&msg, NULL, 0, 0))
        DispatchMessage(&msg);

    return 0;
}

LRESULT CALLBACK WndProc(HWND hWnd, UINT message, WPARAM wParam, LPARAM lParam)
{
    switch (message)
    {
    case WM_CREATE:
    {
        HINSTANCE hInstance = (HINSTANCE)GetWindowLongPtr(hWnd, GWLP_HINSTANCE);
        TCHAR buff[32];

        for (int i = 0; i < BUTTON_COUNT; i++)
        {
            int y = TOP + i * ROW_STEP;

            wsprintf(buff, TEXT("Baton %d"), i + 1);
            if (!CreateWindow(TEXT("BUTTON"), buff, WS_CHILD | WS_VISIBLE | BS_PUSHBUTTON, LEFT, y, ITEM_W, ROW_H, hWnd, (HMENU)(INT_PTR)(IDC_BUTTON_BASE + i), hInstance, NULL))
                return -1;

            wsprintf(buff, TEXT("Radiobaton %d"), i + 1);
            if (!CreateWindow(TEXT("BUTTON"), buff, WS_CHILD | WS_VISIBLE | BS_RADIOBUTTON, LEFT + ITEM_W + GAP, y, ITEM_W, ROW_H, hWnd, (HMENU)(INT_PTR)(IDC_RADIO_BASE + i), hInstance, NULL))
                return -1;
        }

        SendDlgItemMessage(hWnd, IDC_BUTTON_BASE + INITIAL_ROW, BM_SETSTATE, TRUE, 0);
        SendDlgItemMessage(hWnd, IDC_RADIO_BASE + INITIAL_ROW, BM_SETCHECK, BST_CHECKED, 0);

        RECT rect;
        GetClientRect(hWnd, &rect);

        int visible = (rect.bottom - TOP - ROW_H) / ROW_STEP + 1;
        if (visible < 1) visible = 1;
        if (visible > BUTTON_COUNT) visible = BUTTON_COUNT;

        SCROLLINFO si = {};
        si.cbSize = sizeof(si);
        si.fMask = SIF_RANGE | SIF_PAGE | SIF_POS;
        si.nMin = 0;
        si.nMax = BUTTON_COUNT - 1;
        si.nPage = visible;
        si.nPos = 0;
        SetScrollInfo(hWnd, SB_VERT, &si, TRUE);

        SendMessage(hWnd, WM_SIZE, 0, 0);
        return 0;
    }

    case WM_SIZE:
    {
        RECT rect;
        GetClientRect(hWnd, &rect);

        int visible = (rect.bottom - TOP - ROW_H) / ROW_STEP + 1;
        if (visible < 1) visible = 1;
        if (visible > BUTTON_COUNT) visible = BUTTON_COUNT;

        SCROLLINFO si = {};
        si.cbSize = sizeof(si);
        si.fMask = SIF_POS;
        GetScrollInfo(hWnd, SB_VERT, &si);

        int top = si.nPos;
        int maxTop = BUTTON_COUNT - visible;

        if (top < 0) top = 0;
        if (top > maxTop) top = maxTop;

        si.fMask = SIF_RANGE | SIF_PAGE | SIF_POS;
        si.nMin = 0;
        si.nMax = BUTTON_COUNT - 1;
        si.nPage = visible;
        si.nPos = top;
        SetScrollInfo(hWnd, SB_VERT, &si, TRUE);

        for (HWND hChild = GetWindow(hWnd, GW_CHILD); hChild != NULL; hChild = GetWindow(hChild, GW_HWNDNEXT))
        {
            int id = GetDlgCtrlID(hChild);
            int row, x;

            if (id >= IDC_BUTTON_BASE && id < IDC_BUTTON_BASE + BUTTON_COUNT)
                row = id - IDC_BUTTON_BASE, x = LEFT;
            else if (id >= IDC_RADIO_BASE && id < IDC_RADIO_BASE + BUTTON_COUNT)
                row = id - IDC_RADIO_BASE, x = LEFT + ITEM_W + GAP;
            else
                continue;

            bool isVisible = row >= top && row < top + visible;
            int y = isVisible ? TOP + (row - top) * ROW_STEP : TOP;

            UINT flags = SWP_NOSIZE | SWP_NOZORDER | SWP_NOACTIVATE;
            flags |= isVisible ? SWP_SHOWWINDOW : SWP_HIDEWINDOW;

            SetWindowPos(hChild, NULL, x, y, 0, 0, flags);
        }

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

        if (HIWORD(wParam) != BN_CLICKED || lParam == 0)
            break;

        int row;

        if (id >= IDC_BUTTON_BASE && id < IDC_BUTTON_BASE + BUTTON_COUNT)
            row = id - IDC_BUTTON_BASE;
        else if (id >= IDC_RADIO_BASE && id < IDC_RADIO_BASE + BUTTON_COUNT)
            row = id - IDC_RADIO_BASE;
        else
            break;

        int oldRow = -1;

        for (int i = 0; i < BUTTON_COUNT; i++)
            if (SendDlgItemMessage(hWnd, IDC_RADIO_BASE + i, BM_GETCHECK, 0, 0) == BST_CHECKED)
            {
                oldRow = i;
                break;
            }

        if (oldRow != -1)
        {
            SendDlgItemMessage(hWnd, IDC_BUTTON_BASE + oldRow, BM_SETSTATE, FALSE, 0);
            SendDlgItemMessage(hWnd, IDC_RADIO_BASE + oldRow, BM_SETCHECK, BST_UNCHECKED, 0);
        }

        SendDlgItemMessage(hWnd, IDC_BUTTON_BASE + row, BM_SETSTATE, TRUE, 0);
        SendDlgItemMessage(hWnd, IDC_RADIO_BASE + row, BM_SETCHECK, BST_CHECKED, 0);

        SCROLLINFO si = {};
        si.cbSize = sizeof(si);
        si.fMask = SIF_ALL;
        GetScrollInfo(hWnd, SB_VERT, &si);

        int top = si.nPos;
        int visible = (int)si.nPage;
        int maxTop = BUTTON_COUNT - visible;

        if (row < top) top = row;
        else if (row >= top + visible) top = row - visible + 1;

        if (top < 0) top = 0;
        if (top > maxTop) top = maxTop;

        si.fMask = SIF_POS;
        si.nPos = top;
        SetScrollInfo(hWnd, SB_VERT, &si, TRUE);

        SendMessage(hWnd, WM_SIZE, 0, 0);
        return 0;
    }

    case WM_VSCROLL:
    {
        SCROLLINFO si = {};
        si.cbSize = sizeof(si);
        si.fMask = SIF_ALL;

        if (!GetScrollInfo(hWnd, SB_VERT, &si))
            return 0;

        int oldPos = si.nPos;
        int newPos = oldPos;
        int maxTop = BUTTON_COUNT - (int)si.nPage;

        switch (LOWORD(wParam))
        {
        case SB_TOP: newPos = 0; break;
        case SB_BOTTOM: newPos = maxTop; break;
        case SB_LINEUP: newPos--; break;
        case SB_LINEDOWN: newPos++; break;
        case SB_PAGEUP: newPos -= (int)si.nPage; break;
        case SB_PAGEDOWN: newPos += (int)si.nPage; break;
        case SB_THUMBTRACK:
        case SB_THUMBPOSITION: newPos = si.nTrackPos; break;
        default: return 0;
        }

        if (newPos < 0) newPos = 0;
        if (newPos > maxTop) newPos = maxTop;
        if (newPos == oldPos) return 0;

        si.fMask = SIF_POS;
        si.nPos = newPos;
        SetScrollInfo(hWnd, SB_VERT, &si, TRUE);

        SendMessage(hWnd, WM_SIZE, 0, 0);
        return 0;
    }

    case WM_DESTROY:
        PostQuitMessage(0);
        return 0;
    }

    return DefWindowProc(hWnd, message, wParam, lParam);
}
