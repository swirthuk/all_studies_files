// Laba7 — кнопки и радио кнопки: нажатая кнопка и отмеченное радио всегда в одной строке.

#include <windows.h>
#include "resource.h"

namespace {

constexpr int kPairs = 1300;                     // число строк "кнопка — радио", всего N = 2 * kPairs элементов
constexpr int kButtonWidth = 100;
constexpr int kButtonHeight = 25;                // шаг строк равен высоте элемента, без промежутков
constexpr int kRadioLeft = 2 * kButtonWidth;     // радио кнопки стоят вторым столбцом
constexpr int kPageRows = 22;                    // число строк, прокручиваемых одной страницей
constexpr int kTextSize = 32;                    // буфер для подписи "Кнопка N" / "Радио N"

struct AppState
{
    HWND hWnd = nullptr;
    HWND hRadio[kPairs] = {};                    // радио не присылают WM_COMMAND, их состояние меняется только кодом
    HWND hButton[kPairs] = {};
    int checkedRow = 0;                          // строка, в которой стоит предметная отметка
    int lineHeight = kButtonHeight;              // может увеличиться, если шрифт не помещается в 25 px
    int contentHeight = 0;
};

AppState* StateOf(HWND hWnd)
{
    return reinterpret_cast<AppState*>(GetWindowLongPtr(hWnd, GWLP_USERDATA));
}

int MaxScrollPos(const AppState* state)
{
    RECT client;
    GetClientRect(state->hWnd, &client);
    return state->contentHeight > client.bottom ? state->contentHeight - client.bottom : 0;
}

void SetRowsPressed(AppState* state, int row)
{
    const int oldRow = state->checkedRow;

    // BS_PUSHBUTTON с включённой отметкой рисуется как нажатая кнопка; клик снимает отметку сам
    SendMessage(state->hButton[oldRow], BM_SETCHECK, BST_UNCHECKED, 0);
    SendMessage(state->hRadio[oldRow], BM_SETCHECK, BST_UNCHECKED, 0);

    SendMessage(state->hButton[row], BM_SETCHECK, BST_CHECKED, 0);
    SendMessage(state->hRadio[row], BM_SETCHECK, BST_CHECKED, 0);
}

void UpdateScrollInfo(const AppState* state)
{
    SCROLLINFO info = {};
    info.cbSize = sizeof(SCROLLINFO);
    info.fMask = SIF_PAGE | SIF_RANGE;
    info.nMin = 0;
    info.nMax = max(state->contentHeight - 1, 0);

    RECT client;
    GetClientRect(state->hWnd, &client);
    info.nPage = client.bottom;
    SetScrollInfo(state->hWnd, SB_VERT, &info, TRUE);
}

void ScrollTo(AppState* state, int pos)
{
    const int current = GetScrollPos(state->hWnd, SB_VERT);
    pos = min(max(pos, 0), MaxScrollPos(state));
    if (pos == current)
        return;

    SetScrollPos(state->hWnd, SB_VERT, pos, TRUE);
    ScrollWindowEx(state->hWnd, 0, current - pos, nullptr, nullptr, nullptr, nullptr, SW_INVALIDATE | SW_ERASE);
    UpdateWindow(state->hWnd);
}

void LayoutControls(AppState* state)
{
    RECT client;
    GetClientRect(state->hWnd, &client);
    const int clientHeight = client.bottom;

    if (clientHeight > 0)
        state->lineHeight = min(max((clientHeight - 1) / 5, kButtonHeight), clientHeight);
    state->contentHeight = kPairs * state->lineHeight;

    for (int row = 0; row < kPairs; ++row)
    {
        const int top = row * state->lineHeight;
        MoveWindow(state->hButton[row], 0, top, kButtonWidth, state->lineHeight, FALSE);
        MoveWindow(state->hRadio[row], kRadioLeft, top, kButtonWidth, state->lineHeight, FALSE);
    }
}

void SetButtonFont(HWND hButton)
{
    HDC screen = GetDC(hButton);
    HGDIOBJ previous = SelectObject(screen, GetStockObject(DEFAULT_GUI_FONT));
    TEXTMETRIC metrics;
    const int height = GetTextMetrics(screen, &metrics) ? metrics.tmHeight + 4 : kTextSize;
    SelectObject(screen, previous);
    ReleaseDC(hButton, screen);

    SendMessage(hButton, WM_SETFONT, reinterpret_cast<WPARAM>(GetStockObject(DEFAULT_GUI_FONT)), FALSE);
    MoveWindow(hButton, 0, 0, kButtonWidth, height, FALSE);
}

void CreateControls(AppState* state, int& count)
{
    wchar_t text[2][kTextSize] = {};
    wchar_t label[kTextSize] = {};

    for (int row = 0; row < kPairs; ++row)
    {
        const int top = row * kButtonHeight;
        const INT_PTR id = row;

        HWND hButton = CreateWindowEx(0, WC_BUTTON, nullptr, WS_CHILD | WS_VISIBLE | WS_TABSTOP | BS_PUSHBUTTON,
            0, top, kButtonWidth, kButtonHeight, state->hWnd,
            reinterpret_cast<HMENU>(id), GetModuleHandle(nullptr), nullptr);
        if (!hButton)
            return;

        state->hButton[row] = hButton;
        SetButtonFont(hButton);

        wsprintf(label, L"Кнопка %d", row + 1);
        SetWindowText(hButton, label);

        HWND hRadio = CreateWindowEx(0, WC_BUTTON, label, WS_CHILD | WS_VISIBLE | BS_RADIOBUTTON,
            kRadioLeft, top, kButtonWidth, kButtonHeight - windowVerticalBorder(state->hWnd), state->hWnd, nullptr, GetModuleHandle(nullptr), nullptr);
        if (!hRadio)
            return;

        wsprintf(label, L"Радио %d", row + 1);
        SetWindowText(hRadio, label);

        state->hRadio[row] = hRadio;
        ++count;
    }
}

} // namespace
