#define STRICT
#define WIN32_LEAN_AND_MEAN
#define M_WIDTH 3000
#define N_HEIGHT 2000
#define K_POINTS 500
#define RADIUS 50


#include <Windows.h>
#include <stdlib.h> // rand()
#include "resource.h"

struct AppState {
    POINT points[K_POINTS]; // Массив сгенерированных координат
    BOOL isCircles;         // Режим отрисовки: FALSE = Квадраты, TRUE = Круги
};

LRESULT CALLBACK WndProc(HWND hWnd, UINT message, WPARAM wParam, LPARAM lParam);

int WINAPI WinMain(_In_ HINSTANCE hInstance, _In_opt_ HINSTANCE, _In_ LPSTR, _In_ int nCmdShow)
{
    LPCTSTR szClass = TEXT("Tester");

    WNDCLASS wndclass = {};
    wndclass.lpfnWndProc = WndProc;
    wndclass.hInstance = hInstance;
    wndclass.lpszClassName = szClass;
    wndclass.hbrBackground = (HBRUSH)(COLOR_WINDOW + 1);
    wndclass.lpszMenuName = MAKEINTRESOURCE(IDC_THETHIRD); // Привязка меню из файла ресурсов

    if (!::RegisterClass(&wndclass)) {
        return -1;
    }

    AppState state = {};
    srand(GetTickCount64()); // миллисекунды с запуска ОС

    for (int i = 0; i < K_POINTS; ++i) {
        state.points[i].x = rand() % M_WIDTH;
        state.points[i].y = rand() % N_HEIGHT;
    }

    int screenW = ::GetSystemMetrics(SM_CXSCREEN); // ширина монитора в пикселях
    int screenH = ::GetSystemMetrics(SM_CYSCREEN); // высота монитора в пикселях
    int winW = screenW * 0.5;
    int winH = screenH * 0.5;

    HWND hWnd = ::CreateWindow(szClass, szClass,
        WS_OVERLAPPEDWINDOW | WS_HSCROLL | WS_VSCROLL,
        (screenW - winW) / 2, (screenH - winH) / 2, winW, winH,
        NULL, NULL, hInstance, &state); // Передаем &state в lParam

    if (!hWnd) return -1;

    ::ShowWindow(hWnd, nCmdShow);

    MSG msg;
    while (::GetMessage(&msg, NULL, 0, 0)) {
        ::DispatchMessage(&msg);
    }

    return 0;
}

LRESULT CALLBACK WndProc(HWND hWnd, UINT message, WPARAM wParam, LPARAM lParam)
{
    AppState* pState = (AppState*)::GetWindowLongPtr(hWnd, GWLP_USERDATA);

    switch (message) {

    case WM_CREATE:
    {
        //Привязываем наши данные (AppState) к "карману" окна
        ::SetWindowLongPtr(hWnd, GWLP_USERDATA, (LONG_PTR)((CREATESTRUCT*)lParam)->lpCreateParams);
        return 0;
    }

    case WM_SIZE:
    {
        if (!pState) return 0;

        SCROLLINFO scrollinfo = {};
        scrollinfo.cbSize = sizeof(scrollinfo); // сообщаем Windows размер структуры в байтах
        scrollinfo.fMask = SIF_RANGE | SIF_PAGE; // только настройки диапазона и размера страницы

        scrollinfo.nMax = M_WIDTH - 1; // размер всего виртуального холста
        scrollinfo.nPage = LOWORD(lParam); // Windows использует это значение, чтобы высчитать длину самого ползунка.
        // Если окно растянуть шире 3000 пикселей, система поймет, что холст влезает целиком, и автоматически спрячет скроллбар.
        ::SetScrollInfo(hWnd, SB_HORZ, &scrollinfo, TRUE); // TRUE говорит системе немедленно перерисовать полосу прокрутки с новыми пропорциями

        scrollinfo.nMax = N_HEIGHT - 1;
        scrollinfo.nPage = HIWORD(lParam);
        ::SetScrollInfo(hWnd, SB_VERT, &scrollinfo, TRUE);
        return 0;
    }

    case WM_COMMAND:
    {
        if (!pState) return 0;

        switch (LOWORD(wParam)) { // система передает служебную информацию о клике.
            //Интересует только младшая половина потому что именно туда Windows аккуратно кладет числовой ID пункта меню
        case ID_EXIT:
            ::DestroyWindow(hWnd);
            break;

        case ID_VIEW_SQUARES:
        case ID_VIEW_CIRCLES:
        {
            pState->isCircles = (LOWORD(wParam) == ID_VIEW_CIRCLES); // равен ли ID нажатой кнопки ID кругов?
            HMENU hMenu = ::GetMenu(hWnd);
            ::EnableMenuItem(hMenu, ID_VIEW_SQUARES, MF_BYCOMMAND | (pState->isCircles ? MF_ENABLED : MF_GRAYED));
            // MF_BYCOMMAND говорит системе искать пункт именно по его ID
            ::EnableMenuItem(hMenu, ID_VIEW_CIRCLES, MF_BYCOMMAND | (pState->isCircles ? MF_GRAYED : MF_ENABLED));
            ::InvalidateRect(hWnd, NULL, TRUE); // объявляет всю клиентскую область окна недействительной, полностью стирает до фона и вызывает WM_PAINT для перерисовки
            break;
        }
        }
        return 0;
    }

    case WM_KEYDOWN:
    {
        // Вся логика прокрутки написана в WM_HSCROLL и WM_VSCROLL
        switch (wParam) { // wParam содержит виртуальный код клавиши
            // ::SendMessage вызывает оконную процедуру этого же окна и ждёт завершения обработки
            // Какая полоса сработала; задаёт код запроса прокрутки; 
        case VK_UP:    ::SendMessage(hWnd, WM_VSCROLL, SB_LINEUP, 0); break; // вверх
        case VK_DOWN:  ::SendMessage(hWnd, WM_VSCROLL, SB_LINEDOWN, 0); break; // вниз
        case VK_PRIOR: ::SendMessage(hWnd, WM_VSCROLL, SB_PAGEUP, 0); break; // вверх на nPage
        case VK_NEXT:  ::SendMessage(hWnd, WM_VSCROLL, SB_PAGEDOWN, 0); break; // вниз на nPage
        case VK_LEFT:  ::SendMessage(hWnd, WM_HSCROLL, SB_LINELEFT, 0); break; // влево 
        case VK_RIGHT: ::SendMessage(hWnd, WM_HSCROLL, SB_LINERIGHT, 0); break; // вправо
        case VK_HOME:  ::SendMessage(hWnd, WM_HSCROLL, SB_LEFT, 0); break; // в крайнее левое положение
        case VK_END:   ::SendMessage(hWnd, WM_HSCROLL, SB_RIGHT, 0); break; // в крайнее правое положение
        }
        return 0;
    }

    case WM_HSCROLL:
    {
        if (!pState) return 0;

        SCROLLINFO scrollinfo = {};
        scrollinfo.cbSize = sizeof(scrollinfo); // сообщает системе версию и размер структуры.
        scrollinfo.fMask = SIF_ALL; // означает «заполни всё»: SIF_RANGE | SIF_PAGE | SIF_POS | SIF_TRACKPOS.
        ::GetScrollInfo(hWnd, SB_HORZ, &scrollinfo);
        // nMin, nMax (диапазон), nPage (размер страницы, то есть ширина видимой области), nPos (текущая позиция), nTrackPos (позиция ползунка при перетаскивании).

        int oldPos = scrollinfo.nPos; // изменилось ли что-то, и узнать величину сдвига для ScrollWindow
        switch (LOWORD(wParam)) {
        case SB_LEFT:       scrollinfo.nPos = scrollinfo.nMin; break; // HOME
        case SB_RIGHT:      scrollinfo.nPos = scrollinfo.nMax; break; // END
        case SB_LINELEFT:   scrollinfo.nPos -= 20; break; // стрелка влево
        case SB_LINERIGHT:  scrollinfo.nPos += 20; break; // стрелка вправо
        case SB_PAGELEFT:   scrollinfo.nPos -= scrollinfo.nPage; break; // клик по полосе левее ползунка
        case SB_PAGERIGHT:  scrollinfo.nPos += scrollinfo.nPage; break; // клик по полосе правее ползунка
        case SB_THUMBTRACK: scrollinfo.nPos = scrollinfo.nTrackPos; break; // перетаскивание ползунка
        }

        scrollinfo.fMask = SIF_POS; // меняем только позицию, а диапазон и страницу не трогаем
        ::SetScrollInfo(hWnd, SB_HORZ, &scrollinfo, TRUE);
        ::GetScrollInfo(hWnd, SB_HORZ, &scrollinfo);

        if (scrollinfo.nPos != oldPos) {
            ::ScrollWindow(hWnd, oldPos - scrollinfo.nPos, 0, NULL, NULL);
            // копирует уже нарисованные пиксели в новое место и помечает освободившуюся полосу как недействительную
        }
        return 0;
    }

    case WM_VSCROLL:
    {
        if (!pState) return 0;

        SCROLLINFO scrollinfo = {};
        scrollinfo.cbSize = sizeof(scrollinfo);
        scrollinfo.fMask = SIF_ALL;
        ::GetScrollInfo(hWnd, SB_VERT, &scrollinfo);

        int oldPos = scrollinfo.nPos;
        switch (LOWORD(wParam)) {
        case SB_TOP:        scrollinfo.nPos = scrollinfo.nMin; break;
        case SB_BOTTOM:     scrollinfo.nPos = scrollinfo.nMax; break;
        case SB_LINEUP:     scrollinfo.nPos -= 20; break; // 20pt
        case SB_LINEDOWN:   scrollinfo.nPos += 20; break;
        case SB_PAGEUP:     scrollinfo.nPos -= scrollinfo.nPage; break;
        case SB_PAGEDOWN:   scrollinfo.nPos += scrollinfo.nPage; break;
        case SB_THUMBTRACK: scrollinfo.nPos = scrollinfo.nTrackPos; break;
        }

        scrollinfo.fMask = SIF_POS;
        ::SetScrollInfo(hWnd, SB_VERT, &scrollinfo, TRUE);
        ::GetScrollInfo(hWnd, SB_VERT, &scrollinfo);

        if (scrollinfo.nPos != oldPos) {
            ::ScrollWindow(hWnd, 0, oldPos - scrollinfo.nPos, NULL, NULL);
        }
        return 0;
    }

    case WM_PAINT:
    {
        PAINTSTRUCT paintstruct;
        HDC hDC = ::BeginPaint(hWnd, &paintstruct);

        if (pState) {
            ::SetTextAlign(hDC, TA_CENTER);
            // TA_CENTER координата x в TextOut считается центром текста по горизонтали номер выравнивается по центру фигуры

            // Читаем актуальный сдвиг напрямую у окна прямо перед рендером
            SCROLLINFO scrollinfo = {};
            scrollinfo.cbSize = sizeof(scrollinfo);
            scrollinfo.fMask = SIF_POS;
            ::GetScrollInfo(hWnd, SB_HORZ, &scrollinfo);
            int currentScrollX = scrollinfo.nPos;

            ::GetScrollInfo(hWnd, SB_VERT, &scrollinfo);
            int currentScrollY = scrollinfo.nPos;

            BOOL(WINAPI * drawShape)(HDC, int, int, int, int) = pState->isCircles ? ::Ellipse : ::Rectangle;
            // Ellipse и Rectangle имеют одинаковую сигнатуру => режим выбирается один раз до цикла, а внутри цикла вызывается просто drawShape(...)
            // переменная может хранить в себе любую функцию, которая возвращает BOOL и принимает 5 аргументов (холст HDC и 4 координаты)

            // Используем системную белую кисть (её не нужно создавать и удалять)
            HBRUSH hWhiteBrush = (HBRUSH)::GetStockObject(WHITE_BRUSH);
            HBRUSH oBrush = (HBRUSH)::SelectObject(hDC, hWhiteBrush);

            for (int i = 0; i < K_POINTS; ++i) {
                int cx = pState->points[i].x - currentScrollX;
                int cy = pState->points[i].y - currentScrollY;

                RECT rcShape = { cx - RADIUS, cy - RADIUS, cx + RADIUS, cy + RADIUS };
                RECT dummy;

                if (::IntersectRect(&dummy, &rcShape, &paintstruct.rcPaint)) {
                    // пересекается ли габаритный прямоугольник нашей текущей фигуры с зоной перерисовки
                    drawShape(hDC, rcShape.left, rcShape.top, rcShape.right, rcShape.bottom);

                    TCHAR szBuf[16]; // берет порядковый номер фигуры i + 1 и превращает его в текстовую строку, записывая в буфер szBuf
                    int len = ::wsprintf(szBuf, TEXT("%d"), i + 1);
                    ::TextOut(hDC, cx, cy, szBuf, len); // вывод текста в центр фигуры
                }
            }

            ::SelectObject(hDC, oBrush);
        }

        ::EndPaint(hWnd, &paintstruct);
        return 0;
    }

    case WM_DESTROY:
        ::PostQuitMessage(0);
        return 0;
    }

    return ::DefWindowProc(hWnd, message, wParam, lParam);
}
