#include <windows.h>
#include "resource.h"

namespace {

constexpr int kPairs = 1300;                        // quantity of button/radio rows (N = 2 * kPairs)
constexpr int kButtonWidth = 100;
constexpr int kButtonHeight = 25;
constexpr int kRowStep = kButtonHeight;             // vertical distance between rows, no gaps
constexpr int kRadioLeft = 2 * kButtonWidth;        // radios are placed in a second column
constexpr int kPageStep = 22;                       // rows scrolled by one page command
constexpr int kMaxLineCount = 100;                  // wsprintf buffer: text + digits only
constexpr int kScrollBarWidth = GetSystemMetrics(SM_CXVSCROLL);

struct AppState
{
    HWND hWnd = nullptr;
    HWND hRadio[kPairs] = {};                       // never receives WM_COMMAND: state changes do not notify
    int checkedRow = 0;                             // row whose radio is marked
    int lineHeight = kRowStep;                      // may be enlarged by the font if it cannot fit the text
    int contentHeight = 0;
};

AppState* StateOf(HWND hWnd)
{
    return reinterpret_cast<AppState*>(GetWindowLongPtr(hWnd, GWLP_USERDATA));
}

void InvalidateRow(AppState* state, int row)
{
    RECT rc{ 0, row * state->lineHeight, 3 * kButtonWidth, (row + 1) * state->lineHeight };
    InvalidateRect(state->hWnd, &rc, TRUE);
}

void SetCheckedRow(AppState* state, int row)
{
    if (row == state->checkedRow)
        return;

    const int oldRow = state->checkedRow;
    state->checkedRow = row;
    InvalidateRow(state, oldRow);
    InvalidateRow(state, row);
}

int ScrollRange(const AppState* state, int clientHeight)
{
    return state->contentHeight > clientHeight ? state->contentHeight - clientHeight : 0;
}

void UpdateScrollInfo(const AppState* state, int clientHeight)
{
    SCROLLINFO info = {};
    info.cbSize = sizeof(SCROLLINFO);
    info.fMask = SIF_RANGE | SIF_PAGE;

    RECT client;
    GetClientRect(state->hWnd, &client);
    info.nMin = 0;
    info.nMax = state->contentHeight - 1;
    info.nPage = client.bottom;
    SetScrollInfo(state->hWnd, SB_VERT, &info, TRUE);
}

int MaxScrollPos(const AppState* state)
{
    RECT client;
    GetClientRect(state->hWnd, &client);
    return ScrollRange(state, client.bottom);
}

void ScrollBy(AppState* state, int delta)
{
    const int pos = min(max(GetScrollPos(state->hWnd, SB_VERT) + delta, 0), MaxScrollPos(state));
    if (pos == GetScrollPos(state->hWnd, SB_VERT))
        return;

    ScrollWindowEx(state->hWnd, 0, -delta, nullptr, nullptr, nullptr, nullptr, SW_INVALIDATE | SW_ERASE);
    SetScrollPos(state->hWnd, SB_VERT, pos, TRUE);
    UpdateWindow(state->hWnd);
}

void EnsureRowVisible(AppState* state, int top, int bottom)
{
    const int pos = GetScrollPos(state->hWnd, SB_VERT);
    RECT client;
    GetClientRect(state->hWnd, &client);
    const int visible = ScrollRange(state, client.bottom);
    int target = min(pos, visible);

    if (bottom - pos > client.bottom)
        target = min(bottom - client.bottom, visible);
    if (top - target < 0)
        target = top;

    target = min(max(target, 0), visible);
    ScrollBy(state, target - pos);
}

void CreateControls(AppState* state, int& count)
{
    TEXTMETRIC metrics;
    HDC screen = GetDC(state->hWnd);
    HGDIOBJ previousFont = SelectObject(screen, GetStockObject(DEFAULT_GUI_FONT));
    GetTextMetrics(screen, &metrics);
    SelectObject(screen, previousFont);
    ReleaseDC(state->hWnd, screen);

    // rows are tighter than the stock font fits, so a font is applied explicitly to draw full text
    state->lineHeight = max(kRowStep, metrics.tmHeight + 4);
    state->contentHeight = kPairs * state->lineHeight;

    wchar_t text[kMaxLineCount];
    for (int row = 0; row < kPairs; ++row)
    {
        const int top = row * state->lineHeight;
        const int bottom = top + state->lineHeight;
        const int textHeight = top + (state->lineHeight - metrics.tmHeight) / 2;

        HWND hButton = CreateWindowEx(0, WC_BUTTON, nullptr,
            WS_CHILD | WS_VISIBLE | WS_TABSTOP | BS_PUSHBUTTON | BS_MULTILINE,
            0, top, kButtonWidth, bottom - top, state->hWnd,
            reinterpret_cast<HMENU>(static_cast<INT_PTR>(row)), GetModuleHandle(nullptr), nullptr);
        if (!hButton)
            return;

        HWND hRadio = CreateWindowEx(0, WC_BUTTON, nullptr,
            WS_CHILD | WS_VISIBLE | BS_RADIOBUTTON | BS_CENTER | BS_MULTILINE,
            kRadioLeft, top, kButtonWidth, bottom - top, state->hWnd, nullptr, GetModuleHandle(nullptr), nullptr);
        if (!hRadio)
            return;

        NormalizeFont(hButton, metrics);
        wsprintf(text, L"Кнопка %d", row + 1);
        SetWindowText(hButton, text);

        NormalizeFont(hRadio, metrics);
        wsprintf(text, L"Радио %d", row + 1);
        SetWindowText(hRadio, text);

        state->hRadio[row] = hRadio;
        ++count;
    }
}

} // namespace
