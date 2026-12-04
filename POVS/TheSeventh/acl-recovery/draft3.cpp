#include <windows.h>
#include "resource.h"

namespace {

constexpr int kPairs = 1300;                  // строка = кнопка + радио; всего N = 2 * kPairs элементов
constexpr int kButtonWidth = 100;
constexpr int kButtonHeight = 25;             // шаг строк (между строками нет промежутка)
constexpr int kRadioLeft = 2 * kButtonWidth;  // радио кнопки идут вторым столбцом
constexpr int kPageRows = 22;                 // строк на одну прокрутку страницей
constexpr int kTextSize = 32;                 // буфер для подписи "Кнопка N" / "Радио N"

struct AppState
{
    HWND hWnd = nullptr;
    HWND hButton[kPairs] = {};
    HWND hRadio[kPairs] = {};                 // радио не присылают WM_COMMAND, их состояние меняется только кодом
    int checkedRow = 0;                       // строка, в которой сейчас отметка
    int lineHeight = kButtonHeight;           // может увеличиться, если шрифт не помещается в 25 px
};

AppState* StateOf(HWND hWnd)
{
    return reinterpret_cast<AppState*>(GetWindowLongPtr(hWnd, GWLP_USERDATA));
}

int ButtonHeight(HWND hwndButton)
{
    RECT rc;
    GetWindowRect(hwndButton, &rc);
    return rc.bottom - rc.top;
}

int PageHeight(HWND hWnd)
{
    RECT rc;
    GetClientRect(hWnd, &rc);
    return rc.bottom;
}

void ScrollTo(AppState* state, int pos)
{
    RECT rc;
    GetClientRect(state->hWnd, &rc);
    const int maxPos = max(kPairs * state->lineHeight - rc.bottom, 0);
    pos = min(max(pos, 0), maxPos);

    const int current = state->lineHeight > 0 ? -rc.top : 0;
    const int delta = pos - current;
    if (delta == 0)
        return;

    ScrollWindowEx(state->hWnd, 0, -delta, nullptr, nullptr, nullptr, nullptr, SW_INVALIDATE | SW_ERASE);
    SetScrollPos(state->hWnd, SB_VERT, pos, TRUE);
}

void UpdateScrollInfo(AppState* state)
{
    RECT rc;
    GetClientRect(state->hWnd, &rc);
    SCROLLINFO info = {};
    info.cbSize = sizeof(SCROLLINFO);
    info.fMask = SIF_RANGE | SIF_PAGE;
    info.nMin = 0;
    info.nMax = max(kPairs * state->lineHeight - 1, 0);
    info.nPage = rc.bottom;
    SetScrollInfo(state->hWnd, SB_VERT, &info, TRUE);
}

} // namespace
