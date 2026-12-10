extends Node2D

var is_running: bool = false
var is_airborne: bool = false
var is_attacking: bool = false


func _process(_delta: float) -> void:
	queue_redraw()


func _draw() -> void:
	var outline := Color("#171923")
	var armor := Color("#7d8798")
	var armor_light := Color("#c1c8d2")
	var armor_dark := Color("#414a5d")
	var cloth := Color("#762f3b")
	var gold := Color("#d5a34f")
	var skin := Color("#d8b18b")
	var steel := Color("#dce4ec")

	# Shadow
	draw_rect(Rect2(-11, 0, 22, 3), Color(0, 0, 0, 0.35))

	# Legs and boots
	draw_rect(Rect2(-7, -7, 6, 8), outline)
	draw_rect(Rect2(1, -7, 6, 8), outline)
	draw_rect(Rect2(-6, -6, 5, 6), armor_dark)
	draw_rect(Rect2(2, -6, 5, 6), armor)
	draw_rect(Rect2(-8, 0, 8, 3), outline)
	draw_rect(Rect2(1, 0, 8, 3), outline)
	draw_rect(Rect2(-7, 0, 7, 2), armor_dark)
	draw_rect(Rect2(2, 0, 6, 2), armor_dark)

	# Cape
	draw_rect(Rect2(-9, -19, 5, 17), outline)
	draw_rect(Rect2(-8, -18, 4, 15), cloth)

	# Body
	draw_rect(Rect2(-8, -21, 16, 15), outline)
	draw_rect(Rect2(-7, -20, 14, 13), armor_dark)
	draw_rect(Rect2(-5, -19, 10, 10), armor)
	draw_rect(Rect2(-4, -18, 3, 5), armor_light)
	draw_rect(Rect2(-2, -8, 5, 2), gold)

	# Head and helmet
	draw_rect(Rect2(-6, -31, 12, 12), outline)
	draw_rect(Rect2(-5, -30, 10, 10), skin)
	draw_rect(Rect2(-7, -32, 14, 7), outline)
	draw_rect(Rect2(-6, -32, 12, 5), armor_light)
	draw_rect(Rect2(-6, -28, 12, 3), armor_dark)
	draw_rect(Rect2(-2, -27, 7, 2), outline)
	draw_rect(Rect2(4, -30, 3, 2), gold)

	# Arm
	draw_rect(Rect2(5, -20, 5, 10), outline)
	draw_rect(Rect2(6, -19, 3, 8), armor_light)

	# Sword
	if is_attacking:
		draw_rect(Rect2(8, -19, 19, 4), outline)
		draw_rect(Rect2(10, -18, 17, 2), steel)
		draw_rect(Rect2(7, -21, 3, 8), gold)
	else:
		draw_rect(Rect2(8, -16, 4, 13), outline)
		draw_rect(Rect2(9, -15, 2, 10), steel)
		draw_rect(Rect2(6, -17, 7, 2), gold)

	# Small motion accent
	if is_running:
		draw_rect(Rect2(-12, -3, 3, 2), gold)
	elif is_airborne:
		draw_rect(Rect2(-11, -1, 3, 2), armor_light)
