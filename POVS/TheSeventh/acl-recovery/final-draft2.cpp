// Лабораторная работа №7: кнопки и радио кнопки.
// Нажатая кнопка и радио кнопка с чёрной отметкой всегда находятся в одной строке.

#include <windows.h>
#include "resource.h"

namespace {

constexpr int kRows = 1300;                  // строк "кнопка — радио", всего N = 2 * kRows элементов
constexpr int kButtonWidth = 100;
constexpr int kButtonHeight = 25;            // шаг строк: между строками нет промежутка
constexpr int kRadioLeft = 2 * kButtonWidth; // радио кнопки стоят вторым столбцом
constexpr int kTextSize = 32;                // буфер для подписи "Кнопка N" / "Радио N"

struct AppState
{
    HWND hWnd = nullptr;
    HWND hButton[kRows] = {};
    HWND hRadio[kRows] = {};                 // радио не присылают WM_COMMAND, их состояние меняется только кодом
    int checkedRow = 0;                      // строка, в которой стоит чёрная отметка
    int lineHeight = kButtonHeight;          // фактическая высота строки (может вырасти под шрифт)
    int contentHeight = 0;                   // высота всех строк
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

// высота строки: в неё должна помещаться подпись кнопки
int LineHeight(HWND hWnd)
{
    HDC hdc = GetDC(hWnd);
    HGDIOBJ previous = SelectObject(hdc, GetStockObject(DEFAULT_GUI_FONT));
    TEXTMETRIC metrics = {};
    GetTextMetrics(hdc, &metrics);
    SelectObject(hdc, previous);
    ReleaseDC(hWnd, hdc);
    return max(kButtonHeight, static_cast<int>(metrics.tmHeight) + 4);
}

bool CreateRowControls(AppState* state, int row, int lineHeight)
{
    wchar_t text[kTextSize];
    const int top = row * lineHeight;
    const HMENU id = reinterpret_cast<HMENU>(static_cast<INT_PTR>(row));

    wsprintf(text, L"Кнопка %d", row + 1);
    HWND hButton = CreateWindowEx(0, L"BUTTON", text, WS_CHILD | WS_VISIBLE | WS_TABSTOP | BS_PUSHBUTTON,
        0, top, kButtonWidth, lineHeight, state->hWnd, id, GetModuleHandle(nullptr), nullptr);
    if (!hButton)
        return false;

    // у радио нет идентификатора: оно меняет состояние только кодом, а WM_COMMAND от него не нужен
    wsprintf(text, L"Радио %d", row + 1);
    HWND hRadio = CreateWindowEx(0, L"BUTTON", text, WS_CHILD | WS_VISIBLE | BS_RADIOBUTTON,
        kRadioLeft, top, kButtonWidth, lineHeight, state->hWnd, nullptr, GetModuleHandle(nullptr), nullptr);
    if (!hRadio)
        return false;

    SendMessage(hButton, WM_SETFONT, reinterpret_cast<WPARAM>(GetStockObject(DEFAULT_GUI_FONT)), FALSE);
    SendMessage(hRadio, WM_SETFONT, reinterpret_cast<WPARAM>(GetStockObject(DEFAULT_GUI_FONT)), FALSE);

    state->hButton[row] = hButton;
    state->hRadio[row] = hRadio;
    return true;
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

int PageStep(const AppState* state)
{
    RECT client;
    GetClientRect(state->hWnd, &client);
    return max(client.bottom / max(state->lineHeight, 1) - 1, 1) * state->lineHeight;
}

LRESULT OnCreate(HWND hWnd)
{
    AppState* state = new AppState;
    state->hWnd = hWnd;
    state->lineHeight = LineHeight(hWnd);
    state->contentHeight = kRows * state->lineHeight;

    SetWindowLongPtr(hWnd, GWLP_USERDATA, reinterpret_cast<LONG_PTR>(state));

    for (int row = 0; row < kRows; ++row)
    {
        if (!CreateRowControls(state, row, state->lineHeight))
            return -1;
    }

    // начальное состояние: зажата первая кнопка, чёрная отметка на её радио
    state->checkedRow = 0;
    SendMessage(state->hButton[0], BM_SETCHECK, BST_CHECKED, 0);
    SendMessage(state->hRadio[0], BM_SETCHECK, BST_CHECKED, 0);

    UpdateScrollInfo(state);
    return 0;
}

void SetRow(AppState* state, int row)
{
    if (row == state->checkedRow)
        return;

    const int oldRow = state->checkedRow;

    // BS_PUSHBUTTON с отметкой рисуется зажатой, BS_RADIOBUTTON — с чёрной точкой.
    // Клик по уже зажатой кнопке снимает её отметку сам, поэтому зажатой остаётся только одна кнопка.
    SendMessage(state->hButton[oldRow], BM_SETCHECK, BST_UNCHECKED, 0);
    SendMessage(state->hRadio[oldRow], BM_SETCHECK, BST_UNCHECKED, 0);
    SendMessage(state->hButton[row], BM_SETCHECK, BST_CHECKED, 0);
    SendMessage(state->hRadio[row], BM_SETCHECK, BST_CHECKED, 0);

    state->checkedRow = row;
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

    // сдвиг содержимого на дельту сохраняет положение остальных строк без перерисовки всего окна
    ScrollWindowEx(state->hWnd, 0, info.nPos - pos, nullptr, nullptr, nullptr, nullptr, SW_INVALIDATE | SW_ERASE);
    info.nPos = pos;
    SetScrollInfo(state->hWnd, SB_VERT, &info, TRUE);
    UpdateWindow(state->hWnd);
}

void ScrollRowIntoView(AppState* state, int row)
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

LRESULT OnCommand(HWND hWnd, WPARAM wParam)
{
    AppState* state = StateOf(hWnd);
    if (state == nullptr)
        return 0;

    if (HIWORD(wParam) == BN_CLICKED)
    {
        const int id = LOWORD(wParam);
        if (id < kRows)
            SetRow(state, id);
        return 0;
    }

    if (LOWORD(wParam) == IDM_EXIT)
        DestroyWindow(hWnd);
    return 0;
}

LRESULT OnVScroll(HWND hWnd, WPARAM wParam)
{
    AppState* state = StateOf(hWnd);
    if (state == nullptr)
        return 0;

    const int pos = GetScrollPos(hWnd, SB_VERT);
    const int page = PageStep(state);
    const int line = state->lineHeight;

    switch (LOWORD(wParam))
    {
    case SB_TOP:         ScrollTo(state, 0); break;
    case SB_BOTTOM:      ScrollTo(state, MaxScrollPos(state)); break;
    case SB_LINEUP:      ScrollTo(state, pos - line); break;
    case SB_LINEDOWN:    ScrollTo(state, pos + line); break;
    case SB_PAGEUP:      ScrollTo(state, pos - page); break;
    case SB_PAGEDOWN:    ScrollTo(state, pos + page); break;
    case SB_THUMBTRACK:
    {
        // HIWORD(wParam) ограничен 16 битами, точное положение берётся из SCROLLINFO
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

bool KeyToScrollCommand(WPARAM key, int& command)
{
    switch (key)
    {
    case VK_UP:    command = SB_LINEUP; return true;
    case VK_DOWN:  command = SB_LINEDOWN; return true;
    case VK_PRIOR: command = SB_PAGEUP; return true;
    case VK_NEXT:  command = SB_PAGEDOWN; return true;
    case VK_HOME:  command = SB_TOP; return true;
    case VK_END:   command = SB_BOTTOM; return true;
    default:       return false;
    }
}

void OnSize(HWND hWnd)
{
    if (const AppState* state = StateOf(hWnd))
        UpdateScrollInfo(state);
}

void OnDestroy(HWND hWnd)
{
    AppState* state = StateOf(hWnd);
    SetWindowLongPtr(hWnd, GWLP_USERDATA, 0);
    delete state;
    PostQuitMessage(0);
}

LRESULT CALLBACK WndProc(HWND hWnd, UINT message, WPARAM wParam, LPARAM lParam)
{
    switch (message)
    {
    case WM_CREATE:      return OnCreate(hWnd);
    case WM_COMMAND:     return OnCommand(hWnd, wParam);
    case WM_VSCROLL:     return OnVScroll(hWnd, wParam);
    case WM_SIZE:        OnSize(hWnd); return 0;
    case WM_KEYDOWN:
    {
        int command = 0;
        if (KeyToScrollCommand(wParam, command))
            SendMessage(hWnd, WM_VSCROLL, command, 0);
        return 0;
    }
    case WM_DESTROY:     OnDestroy(hWnd); return 0;
    default:             return DefWindowProc(hWnd, message, wParam, lParam);
    }
}

} // namespace

int APIENTRY wWinMain(HINSTANCE hInstance, HINSTANCE, PWSTR, int nCmdShow)
{
    const wchar_t kClassName[] = L"Laba7Window";

    WNDCLASS wc = {};
    wc.lpfnWndProc = WndProc;
    wc.hInstance = hInstance;
    wc.hIcon = LoadIcon(hInstance, MAKEINTRESOURCE(IDI_LABA7));
    wc.hCursor = LoadCursor(nullptr, IDC_ARROW);
    wc.hbrBackground = static_cast<HBRUSH>(GetStockObject(WHITE_BRUSH));
    wc.lpszClassName = kClassName;

    if (!RegisterClass(&wc))
        return 1;

    const int width = GetSystemMetrics(SM_CXSCREEN) * 7 / 10;
    const int height = GetSystemMetrics(SM_CYSCREEN) * 7 / 10;

    HWND hWnd = CreateWindowEx(0, kClassName, L"Лабораторная работа №7", WS_OVERLAPPEDWINDOW,
        (GetSystemMetrics(SM_CXSCREEN) - width) / 2, (GetSystemMetrics(SM_CYSCREEN) - height) / 2,
        width, height, nullptr, LoadMenu(hInstance, MAKEINTRESOURCE(IDR_MENU1)), hInstance, nullptr);
    if (!hWnd)
        return 1;

    ShowWindow(hWnd, nCmdShow);
    UpdateWindow(hWnd);

    MSG msg;
    while (GetMessage(&msg, nullptr, 0, 0) > 0)
    {
        TranslateMessage(&msg);
        DispatchMessage(&msg);
    }
    return static_cast<int>(msg.wParam);
}
