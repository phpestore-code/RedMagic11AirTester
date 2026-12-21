extends Control

const W := 926.0
const H := 2048.0
const BG := Color("#07080b")
const PANEL := Color("#111217")
const BORDER := Color("#55575d")
const GREEN := Color("#39d783")
const GOLD := Color("#ffcf4c")
const MUTED := Color("#c2c3c8")
var scale_factor := 1.0
var dialog: AcceptDialog
var search_dialog: ConfirmationDialog
var search_line: LineEdit

func _ready() -> void:
    get_viewport().size_changed.connect(_layout)
    _layout()

func _layout() -> void:
    for child in get_children():
        child.queue_free()
    scale_factor = min(size.x / W, size.y / H)
    var root := Control.new()
    root.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
    add_child(root)
    var bg := ColorRect.new()
    bg.color = BG
    bg.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
    root.add_child(bg)
    var art := Control.new()
    art.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
    art.draw.connect(func(): pass)
    root.add_child(art)
    _add_background_shapes(art)
    _label(root, "7:20", 108, 25, 180, 54, 29, Color.WHITE, true)
    _label(root, "▮▮  ◉  ▰", 680, 25, 180, 54, 25, Color.WHITE, true)
    _panel(root, Rect2(42,126,842,252), 56)
    _label(root, "🟢  Сберегай · Основной счёт", 78,158,740,52,27,Color("#eeeeef"),true)
    _label(root, "Счёт арестован", 78,220,730,76,58,Color.WHITE,true)
    _label(root, "ФССП: счёт арестован", 78,316,570,42,27,Color("#ef7777"),true)
    _draw_sparkline(root)
    _panel(root, Rect2(42,400,842,110), 52)
    _label(root, "👛  Наличные", 72,420,420,40,28,Color.WHITE,true)
    _label(root, "Арест: половина дохода — приставам", 168,462,480,34,22,MUTED,true)
    _label(root, "1 272 000 ₽", 600,425,250,52,39,GOLD,true)
    _panel(root, Rect2(42,534,404,242), 54)
    _panel(root, Rect2(480,534,404,242), 54)
    _label(root, "41", 80,552,128,100,60,GREEN,true)
    _label(root, "Уровень · ID 82068343", 78,670,340,36,23,Color.WHITE,true)
    _label(root, "3 774 / 5 884 XP", 78,710,340,38,26,Color.WHITE,true)
    _label(root, "🔨  Аукцион", 514,566,330,48,29,Color.WHITE,true)
    _label(root, "5 лотов", 514,626,330,55,42,Color.WHITE,true)
    _label(root, "Новый через 1:20", 514,688,330,35,23,MUTED)
    _label(root, "День 3553", 514,728,330,35,23,MUTED)
    var items := [
        ["Подработка","💼"],["АвтоТорг","🔵"],["Маркетплейс","🛍"],["Телега","➤"],
        ["Автосалон","🚘"],["СТО","🔧"],["ТаксоGO","Go"],["Аукцион Live","🔨"],
        ["Недвижимость","🏠"],["Автоклубы","🛡"],["VIP","👑"],["Настройки","⚙"],
        ["Бизнес","🏢"],["Азарт","🎲"],["Улица","⚔"],["Сервисы","▦"]
    ]
    var start_y := 812.0
    for i in range(items.size()):
        var col := i % 4
        var row := i / 4
        var x := 58.0 + col * 202.0
        var y := start_y + row * 202.0
        var name: String = items[i][0]
        var glyph: String = items[i][1]
        var tile := Button.new()
        tile.position = Vector2(x, y)
        tile.size = Vector2(150, 150)
        tile.text = glyph
        tile.add_theme_font_size_override("font_size", 62 if glyph.length() < 3 else 48)
        tile.add_theme_color_override("font_color", GOLD)
        tile.add_theme_stylebox_override("normal", _tile_style(i))
        tile.add_theme_stylebox_override("hover", _tile_style(i).duplicate())
        tile.add_theme_stylebox_override("pressed", _tile_style(i).duplicate())
        tile.pressed.connect(_open_section.bind(name))
        root.add_child(tile)
        _label(root, name, x - 14, y + 151, 178, 42, 21, Color.WHITE, true, HORIZONTAL_ALIGNMENT_CENTER)
    var search := Button.new()
    search.text = "⌕   Поиск"
    search.position = Vector2(344,1640)
    search.size = Vector2(238,70)
    search.add_theme_font_size_override("font_size", 28)
    search.add_theme_color_override("font_color", Color.WHITE)
    search.add_theme_stylebox_override("normal", _rounded_style(Color("#17181d"), BORDER, 36, 2))
    search.pressed.connect(_open_search)
    root.add_child(search)
    _panel(root, Rect2(26,1808,874,196), 58)
    var dock := [["☑","Главная"],["💼","Портфель"],["🏠","Гараж"],["▦","Профиль"]]
    for i in range(4):
        var b := Button.new()
        b.position = Vector2(66 + i*218, 1832)
        b.size = Vector2(140,145)
        b.text = dock[i][0]
        b.add_theme_font_size_override("font_size", 64)
        b.add_theme_color_override("font_color", GREEN if i == 0 else GOLD)
        b.add_theme_stylebox_override("normal", _tile_style(i))
        b.pressed.connect(_open_section.bind(dock[i][1]))
        root.add_child(b)
    _label(root, "●", 320, 2000, 286, 26, 20, Color.WHITE, true, HORIZONTAL_ALIGNMENT_CENTER)
    dialog = AcceptDialog.new()
    dialog.title = "Сберегай"
    add_child(dialog)
    search_dialog = ConfirmationDialog.new()
    search_dialog.title = "Поиск по разделам"
    search_line = LineEdit.new()
    search_line.placeholder_text = "Введите название раздела"
    search_line.custom_minimum_size = Vector2(520, 64)
    search_dialog.add_child(search_line)
    search_dialog.confirmed.connect(func():
        _open_section("Поиск: " + search_line.text)
    )
    add_child(search_dialog)

func _add_background_shapes(parent: Control) -> void:
    var band := ColorRect.new()
    band.color = Color("#0c0d12")
    band.position = Vector2(-260, 100)
    band.size = Vector2(1450, 430)
    band.rotation = -0.72
    parent.add_child(band)
    var band2 := ColorRect.new()
    band2.color = Color("#101116")
    band2.position = Vector2(-180, 1430)
    band2.size = Vector2(1400, 250)
    band2.rotation = -0.55
    parent.add_child(band2)

func _panel(parent: Control, rect: Rect2, radius: int) -> void:
    var p := Panel.new()
    p.position = rect.position
    p.size = rect.size
    p.add_theme_stylebox_override("panel", _rounded_style(PANEL, BORDER, radius, 2))
    parent.add_child(p)

func _label(parent: Control, text: String, x: float, y: float, w: float, h: float, font_size: int, color: Color, bold := false, align := HORIZONTAL_ALIGNMENT_LEFT) -> void:
    var l := Label.new()
    l.text = text
    l.position = Vector2(x,y)
    l.size = Vector2(w,h)
    l.horizontal_alignment = align
    l.vertical_alignment = VERTICAL_ALIGNMENT_CENTER
    l.add_theme_font_size_override("font_size", font_size)
    l.add_theme_color_override("font_color", color)
    if bold:
        l.add_theme_color_override("font_shadow_color", Color(0,0,0,0.35))
    parent.add_child(l)

func _rounded_style(fill: Color, stroke: Color, radius: int, border_width: int) -> StyleBoxFlat:
    var s := StyleBoxFlat.new()
    s.bg_color = fill
    s.border_color = stroke
    s.set_border_width_all(border_width)
    s.set_corner_radius_all(radius)
    s.content_margin_left = 12
    s.content_margin_right = 12
    s.content_margin_top = 8
    s.content_margin_bottom = 8
    return s

func _tile_style(index: int) -> StyleBoxFlat:
    var colors := [Color("#273344"),Color("#e9edf0"),Color("#a8e95e"),Color("#182536"),Color("#303c55"),Color("#c84235"),Color("#24262a"),Color("#8c1837"),Color("#1670df"),Color("#e9a932"),Color("#282318"),Color("#7d8792"),Color("#20283c"),Color("#27382e"),Color("#30262b"),Color("#252a37")]
    var s := _rounded_style(colors[index % colors.size()], Color("#54565c"), 28, 1)
    return s

func _draw_sparkline(parent: Control) -> void:
    var l := Label.new()
    l.text = "▁ ▂ ▂ ▃ ▄ ▄ ▅ ▆ ▇"
    l.position = Vector2(630,250)
    l.size = Vector2(210,60)
    l.add_theme_font_size_override("font_size", 26)
    l.add_theme_color_override("font_color", GREEN)
    parent.add_child(l)

func _open_section(name: String) -> void:
    dialog.dialog_text = "Раздел «%s»\n\nМакет меню Сберегай на Godot. Экран раздела можно наполнить реальными функциями." % name
    dialog.popup_centered()

func _open_search() -> void:
    search_line.text = ""
    search_dialog.popup_centered()
