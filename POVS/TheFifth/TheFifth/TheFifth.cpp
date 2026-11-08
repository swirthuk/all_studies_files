#define STRICT
#define WIN32_LEAN_AND_MEAN

#include <Windows.h>
#include <stdlib.h> // Для макроса _countof
#include "Resource.h"

// Константы времени компиляции (не являются изменяемыми глобальными переменными)
const UINT_PTR TIMER_ID = 1;
const UINT     TIMER_DELAY = 100; // 100 мс (10 кадров в секунду)
const int      STEP_ANGLE = 300; // Шаг K = 30 градусов (в десятых долях градуса)
const int      STEP_HEIGHT = 4;   // Шаг изменения высоты шрифта
const int      MIN_HEIGHT = 8;   // Минимальная высота шрифта

const TCHAR SZ_TEXT[] = TEXT("Test string");
const int   TEXT_LEN = _countof(SZ_TEXT) - 1; // Длина известна на этапе компиляции (без вызовов lstrlen)

struct AppState {
    LOGFONT lf;        // Заполняется один раз; меняются только угол и высота
    HFONT   hFont;     // Кэшированный дескриптор шрифта
    HMENU   hMenu;     // Кэшированный дескриптор меню окна
    BOOL    isRunning; // Флаг работы таймера
};

// Пересоздание шрифта без повторного заполнения всей структуры LOGFONT
inline void UpdateAppFont(AppState* pState)
{
    if (pState->hFont) {
        ::DeleteObject(pState->hFont);
    }
    pState->hFont = ::CreateFontIndirect(&pState->lf);
}

LRESULT CALLBACK WndProc(HWND hWnd, UINT message, WPARAM wParam, LPARAM lParam);

int WINAPI WinMain(
    _In_ HINSTANCE hInstance,
    _In_opt_ HINSTANCE,
    _In_ LPSTR,
    _In_ int nCmdShow)
{
    LPCTSTR szClass = TEXT("Tester");

    WNDCLASS wndclass = {};
    // CS_HREDRAW | CS_VREDRAW автоматически перерисовывают окно при изменении его размеров
    // без необходимости добавлять нестандартный для задания обработчик WM_SIZE
    wndclass.style = CS_HREDRAW | CS_VREDRAW;
    wndclass.lpfnWndProc = WndProc;
    wndclass.hInstance = hInstance;
    wndclass.hIcon = ::LoadIcon(NULL, IDI_APPLICATION);
    wndclass.hCursor = ::LoadCursor(NULL, IDC_ARROW);
    wndclass.hbrBackground = (HBRUSH)(COLOR_WINDOW + 1);
    wndclass.lpszMenuName = MAKEINTRESOURCE(IDC_THEFIFTH);
    wndclass.lpszClassName = szClass;

    if (!::RegisterClass(&wndclass)) {
        return FALSE;
    }

    // Локальное состояние приложения (без глобальных переменных)
    // Заполняем неизменяемые поля LOGFONT ровно один раз за всё время работы программы
    AppState state = {};
    state.lf.lfHeight = 40;
    state.lf.lfEscapement = 0; // Угол наклона строки
    state.lf.lfOrientation = 0; // Угол наклона отдельных символов
    state.lf.lfWeight = FW_BOLD;       // 700 (как в образце)
    state.lf.lfCharSet = RUSSIAN_CHARSET;
    state.lf.lfOutPrecision = OUT_TT_ONLY_PRECIS; // Только TrueType, чтобы гарантировать вращение
    state.lf.lfClipPrecision = CLIP_DEFAULT_PRECIS;
    state.lf.lfQuality = PROOF_QUALITY;
    state.lf.lfPitchAndFamily = VARIABLE_PITCH | FF_SWISS;
    ::lstrcpy(state.lf.lfFaceName, TEXT("Arial"));

    // Центрирование окна (размер в половину экрана, как в эталоне)
    int screenW = ::GetSystemMetrics(SM_CXSCREEN);
    int screenH = ::GetSystemMetrics(SM_CYSCREEN);
    int winW = screenW / 2;
    int winH = screenH / 2;
    int posX = (screenW - winW) / 2;
    int posY = (screenH - winH) / 2;

    HWND hWnd = ::CreateWindow(
        szClass,
        TEXT("Tester"),
        WS_OVERLAPPEDWINDOW,
        posX, posY, winW, winH,
        NULL, NULL, hInstance, &state);

    if (!hWnd) {
        return FALSE;
    }

    ::ShowWindow(hWnd, nCmdShow);

    MSG msg;
    while (::GetMessage(&msg, NULL, 0, 0)) {
        ::DispatchMessage(&msg);
    }

    return (int)msg.wParam;
}

LRESULT CALLBACK WndProc(HWND hWnd, UINT message, WPARAM wParam, LPARAM lParam)
{
    AppState* pState = (AppState*)::GetWindowLongPtr(hWnd, GWLP_USERDATA);

    switch (message) {

    case WM_CREATE:
    {
        CREATESTRUCT* pCS = (CREATESTRUCT*)lParam;
        pState = (AppState*)pCS->lpCreateParams;
        ::SetWindowLongPtr(hWnd, GWLP_USERDATA, (LONG_PTR)pState);

        // Кэшируем дескриптор меню и задаем начальное состояние кнопок
        pState->hMenu = ::GetMenu(hWnd);
        ::EnableMenuItem(pState->hMenu, ID_START, MF_BYCOMMAND | MF_ENABLED);
        ::EnableMenuItem(pState->hMenu, IDM_STOP, MF_BYCOMMAND | MF_GRAYED);

        // Создаем начальный шрифт один раз при инициализации окна
        UpdateAppFont(pState);
        return 0;
    }

    case WM_COMMAND:
    {
        switch (LOWORD(wParam)) {
        case IDM_EXIT:
            ::DestroyWindow(hWnd);
            break;

        case ID_START:
            if (!pState->isRunning) {
                ::SetTimer(hWnd, TIMER_ID, TIMER_DELAY, NULL);
                pState->isRunning = TRUE;

                ::EnableMenuItem(pState->hMenu, ID_START, MF_BYCOMMAND | MF_GRAYED);
                ::EnableMenuItem(pState->hMenu, IDM_STOP, MF_BYCOMMAND | MF_ENABLED);
            }
            break;

        case IDM_STOP:
            if (pState->isRunning) {
                ::KillTimer(hWnd, TIMER_ID);
                pState->isRunning = FALSE;

                ::EnableMenuItem(pState->hMenu, ID_START, MF_BYCOMMAND | MF_ENABLED);
                ::EnableMenuItem(pState->hMenu, IDM_STOP, MF_BYCOMMAND | MF_GRAYED);
            }
            break;
        }
        return 0;
    }

    case WM_TIMER:
    {
        // Поворачиваем на шаг K (30 градусов = 300 десятых долей)
        pState->lf.lfEscapement = (pState->lf.lfEscapement + STEP_ANGLE) % 3600;
        pState->lf.lfOrientation = pState->lf.lfEscapement;

        UpdateAppFont(pState);
        ::InvalidateRect(hWnd, NULL, TRUE);
        return 0;
    }

    case WM_LBUTTONUP:
    {
        // Отпускание ЛКМ увеличивает высоту шрифта
        pState->lf.lfHeight += STEP_HEIGHT;
        UpdateAppFont(pState);
        ::InvalidateRect(hWnd, NULL, TRUE);
        return 0;
    }

    case WM_RBUTTONUP:
    {
        // Отпускание ПКМ уменьшает высоту шрифта (не ниже порога MIN_HEIGHT)
        if (pState->lf.lfHeight - STEP_HEIGHT >= MIN_HEIGHT) {
            pState->lf.lfHeight -= STEP_HEIGHT;
            UpdateAppFont(pState);
            ::InvalidateRect(hWnd, NULL, TRUE);
        }
        return 0;
    }

    case WM_PAINT:
    {
        PAINTSTRUCT ps;
        HDC hDC = ::BeginPaint(hWnd, &ps);

        RECT rcClient;
        ::GetClientRect(hWnd, &rcClient);

        ::SetBkMode(hDC, TRANSPARENT);
        // Привязка точки вывода к центру строки и базовой линии
        ::SetTextAlign(hDC, TA_CENTER | TA_BASELINE);

        HFONT hOldFont = (HFONT)::SelectObject(hDC, pState->hFont);

        // В клиентских координатах left и top всегда равны 0, поэтому делим right и bottom пополам
        ::TextOut(hDC, rcClient.right / 2, rcClient.bottom / 2, SZ_TEXT, TEXT_LEN);

        ::SelectObject(hDC, hOldFont);

        ::EndPaint(hWnd, &ps);
        return 0;
    }

    case WM_DESTROY:
    {
        if (pState->isRunning) {
            ::KillTimer(hWnd, TIMER_ID);
        }
        if (pState->hFont) {
            ::DeleteObject(pState->hFont);
        }
        ::PostQuitMessage(0);
        return 0;
    }
    }

    return ::DefWindowProc(hWnd, message, wParam, lParam);
}