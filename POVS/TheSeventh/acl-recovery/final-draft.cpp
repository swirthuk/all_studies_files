// Лабораторная работа №7: кнопки и радио кнопки.
// Нажатая кнопка и радио кнопка с чёрной отметкой всегда находятся в одной строке.

#include <windows.h>
#include "resource.h"

namespace {

constexpr int kRows = 1300;                 // число строк "кнопка — радио", всего N = 2 * kRows элементов
constexpr int kButtonWidth = 100;
constexpr int kButtonHeight = 25;           // шаг строк: между строками нет промежутка
constexpr int kRadioLeft = 2 * kButtonWidth; // радио кнопки стоят вторым столбцом
constexpr int kPageRows = 22;               // число строк, прокручиваемых одной страницей
constexpr int kTextSize = 32;               // буфер для подписи "Кнопка N" / "Радио N"

struct AppState
{
    HWND hWnd = nullptr;
    HWND hButton[kRows] = {};
    HWND hRadio[kRows] = {};                // радио не присылают WM_COMMAND, их состояние меняется только кодом
    int checkedRow = 0;                     // строка, в которой стоит чёрная отметка
    int lineHeight = kButtonHeight;         // фактическая высота строки (может вырасти под шрифт)
    int contentHeight = 0;                  // высота всех строк
};

AppState* StateOf(HWND hWnd)
{
    return reinterpret_cast<AppState*>(GetWindowLongPtr(hWnd, GWLP_USERDATA));
}

int MaxScrollPos(const AppState* state)
{
    RECT client;
    GetClientRect(state->hWnd, &client);
    return max(state->contentHeight - client.bottom, 0);
}

void SetRow(AppState* state, int row)
{
    if (row == state->checkedRow)
        return;

    const int oldRow = state->checkedRow;

    // BS_PUSHBUTTON с отметкой рисуется как зажатая кнопка, BS_RADIOBUTTON — с чёрной точкой;
    // клик по кнопке снимает её отметку сам, поэтому нажатой всегда рисуется только одна кнопка.
    SendMessage(state->hButton[oldRow], BM_SETCHECK, BST_UNCHECKED, 0);
    SendMessage(state->hRadio[oldRow], BM_SETCHECK, BST_UNCHECKED, 0);
    SendMessage(state->hButton[row], BM_SETCHECK, BST_CHECKED, 0);
    SendMessage(state->hRadio[row], BM_SETCHECK, BST_CHECKED, 0);

    state->checkedRow = row;
}

void UpdateScrollInfo(const AppState* state)
{
    SCROLLINFO info = {};
    info.cbSize = sizeof(SCROLLINFO);
    info.fMask = SIF_RANGE | SIF_PAGE;
    info.nMin = 0;
    info.nMax = max(state->contentHeight - 1, 0);

    RECT client;
    GetClientRect(state->hWnd, &client);
    info.nPage = client.bottom;
    SetScrollInfo(state->hWnd, SB_VERT, &info, TRUE);
}

void ScrollTo(AppState* state, int pos)
{
    pos = min(max(pos, 0), MaxScrollPos(state));

    SCROLLINFO info = {};
    info.cbSize = sizeof(SCROLLINFO);
    info.fMask = SIF_POS;
    GetScrollInfo(state->hWnd, SB_VERT, &info);
    if (pos == info.nPos)
        return;

    const int delta = info.nPos - pos;
    info.nPos = pos;
    SetScrollInfo(state->hWnd, SB_VERT, &info, TRUE);
    ScrollWindowEx(state->hWnd, 0, delta, nullptr, nullptr, nullptr, nullptr, SW_INVALIDATE | SW_ERASE);
    UpdateWindow(state->hWnd);
}

void ScrollToRow(AppState* state, int row)
{
    const int top = row * state->lineHeight;
    const int bottom = top + state->lineHeight;
    const int pos = GetScrollPos(state->hWnd, SB_VERT);

    RECT client;
    GetClientRect(state->hWnd, &client);
    if (top < pos)
        ScrollTo(state, top);
    else if (bottom > pos + client.bottom)
        ScrollTo(state, bottom - client.bottom);
}

void Layout(AppState* state)
{
    TEXTMETRIC metrics;
    HDC hdc = GetDC(state->hWnd);
    HGDIOBJ previousFont = SelectObject(hdc, GetStockObject(DEFAULT_GUI_FONT));
    GetTextMetrics(hdc, &metrics);
    SelectObject(hdc, previousFont);
    ReleaseDC(state->hWnd, hdc);

    state->lineHeight = max(kButtonHeight, metrics.tmHeight + 4);
    state->contentHeight = kRows * state->lineHeight;

    for (int row = 0; row < kRows; ++row)
    {
        const int top = row * state->lineHeight;
        MoveWindow(state->hButton[row], 0, top, kButtonWidth, state->lineHeight, FALSE);
        MoveWindow(state->hRadio[row], kRadioLeft, top, kButtonWidth, state->lineHeight, FALSE);
    }
    UpdateScrollInfo(state);
}

bool CreateRowControls(AppState* state, int row)
{
    wchar_t text[kTextSize];
    const int top = row * state->lineHeight;
    const INT_PTR id = row;

    wsprintf(text, L"Кнопка %d", row + 1);
    HWND hButton = CreateWindowEx(0, WC_BUTTON, text, WS_CHILD | WS_VISIBLE | BS_PUSHBUTTON,
        0, top, kButtonWidth, state->lineHeight, state->hWnd,
        reinterpret_cast<HMENU>(id), GetModuleHandle(nullptr), nullptr);
    if (!hButton)
        return false;

    wsprintf(text, L"Радио %d", row + 1);
    HWND hRadio = CreateWindowEx(0, WC_BUTTON, text, WS_CHILD | WS_VISIBLE | BS_RADIOBUTTON,
        kRadioLeft, top, kButtonWidth, state->lineHeight, state->hWnd, nullptr, GetModuleHandle(nullptr), nullptr);
    if (!hRadio)
        return false;

    SendMessage(hButton, WM_SETFONT, reinterpret_cast<WPARAM>(GetStockObject(DEFAULT_GUI_FONT)), FALSE);
    SendMessage(hRadio, WM_SETFONT, reinterpret_cast<WPARAM>(GetStockObject(DEFAULT_GUI_FONT)), FALSE);

    state->hButton[row] = hButton;
    state->hRadio[row] = hRadio;
    return true;
}

int VerticalScrollPages(int clientHeight, int lineHeight)
{
    return max(clientHeight / max(lineHeight, 1) - 1, 1);
}

LRESULT OnCreate(HWND hWnd, LPCREATESTRUCT create)
{
    HWND hMenu = static_cast<HWND>(create->hMenu);
    AppState* state = new AppState;
    state->hWnd = hWnd;

    HDC hdc = GetDC(hWnd);
    HGDIOBJ previousFont = SelectObject(hdc, GetStockObject(DEFAULT_GUI_FONT));
    TEXTMETRIC metrics;
    GetTextMetrics(hdc, &metrics);
    SelectObject(hdc, previousFont);
    ReleaseDC(hWnd, hdc);
    state->lineHeight = max(kButtonHeight, metrics.tmHeight + 4);

    if (hBarWindow != nullptr)
    {
    }

    SetWindowLongPtr(hWnd, GWLP_USERDATA, reinterpret_cast<LONG_PTR>(state));

    int created = 0;
    for (int row = 0; row < kRows; ++row)
    {
        if (!CreateRowControls(state, row))
            return -1;
        ++created;
    }

    // начальное состояние: нажата первая кнопка, отметка на её радио
    state->lineHeight = kButtonHeight;
    state->hButton[0] = GetDlgItem(hWnd, 0);
    state->hRadio[0] = static_cast<HWND>(GetWindowLongPtr(state->hButton[0], GWLP_HWNDPARENT));
    SetRow(state, 0);
    state->checkedRow = 0;

    UpdateScrollInfo(state);
    return 0;
}

LRESULT OnCommand(HWND hWnd, WPARAM wParam, LPARAM lParam)
{
    const int id = LOWORD(wParam);
    if (id == IDM_EXIT)
    {
        DestroyWindow(hWnd);
        return 0;
    }

    AppState* state = StateOf(hWnd);
    if (state == nullptr || HIWORD(wParam) != BN_CLICKED || reinterpret_cast<HWND>(lParam) == nullptr)
        return 0;

    if (id < 0 || id >= kRows || state->hButton[id] != reinterpret_cast<HWND>(lParam))
        return 0;

    SetRow(state, id);
    ScrollToRow(state, id);
    return 0;
}

LRESULT OnVScroll(HWND hWnd, WPARAM wParam)
{
    AppState* state = StateOf(hWnd);
    if (state == nullptr)
        return 0;

    RECT client;
    GetClientRect(hWnd, &client);
    const int page = VerticalScrollPages(client.bottom, state->lineHeight) * state->lineHeight;
    const int pos = GetScrollPos(hWnd, SB_VERT);

    switch (LOWORD(wParam))
    {
    case SB_TOP:
        ScrollTo(state, 0);
        break;
    case SB_BOTTOM:
        ScrollTo(state, MaxScrollPos(state));
        break;
    case SB_LINEUP:
        ScrollTo(state, pos - state->lineHeight);
        break;
    case SB_LINEDOWN:
        ScrollTo(state, pos + state->lineHeight);
        break;
    case SB_PAGEUP:
        ScrollTo(state, pos - page);
        break;
    case SB_PAGEDOWN:
        ScrollTo(state, pos + page);
        break;
    case SB_THUMBTRACK:
    case SB_THUMBPOSITION:
    {
        SCROLLINFO info = {};
        info.cbSize = sizeof(SCROLLINFO);
        info.fMask = SIF_TRACKPOS;
        GetScrollInfo(hWnd, SB_VERT, &info);
        ScrollTo(state, info.nTrackPos);
        break;
    }
    default:
        break;
    }
    return 0;
}

void OnKey(HWND hWnd, WPARAM key)
{
    int command = -1;
    switch (key)
    {
    case VK_UP:    command = SB_LINEUP; break;
    case VK_DOWN:  command = SB_LINEDOWN; break;
    case VK_PRIOR: command = SB_PAGEUP; break;
    case VK_NEXT:  command = SB_PAGEDOWN; break;
    case VK_HOME:  command = SB_TOP; break;
    case VK_END:   command = SB_BOTTOM; break;
    default: return;
    }
    SendMessage(hWnd, WM_VSCROLL, MAKEWPARAM(command, 0), 0);
}

LRESULT OnSize(HWND hWnd)
{
    AppState* state = StateOf(hWnd);
    if (state != nullptr)
        UpdateScrollInfo(state);
    return 0;
}

void OnDestroy(HWND hWnd)
{
    SetWindowLongPtr(hWnd, GWLP_USERDATA, 0);
    delete StateOf(hWnd);
    PostQuitMessage(0);
}

} // namespace
