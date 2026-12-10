extends Node2D


func _draw() -> void:
	draw_rect(Rect2(-1200, -900, 2400, 1140), Color("#10131e"))
	draw_rect(Rect2(-1200, -260, 2400, 500), Color("#171b29"))

	# Distant ruined towers
	for i in range(-10, 11):
		var x := float(i * 115)
		var height := 55.0 + float(abs(i * 37) % 95)
		draw_rect(Rect2(x, 238.0 - height, 24, height), Color("#202638"))
		draw_rect(Rect2(x - 5, 233.0 - height, 34, 7), Color("#292f42"))
		draw_rect(Rect2(x + 5, 238.0 - height + 12, 4, 9), Color("#34344a"))

	# Ground and stone seams
	draw_rect(Rect2(-1200, 240, 2400, 800), Color("#292b35"))
	draw_rect(Rect2(-1200, 240, 2400, 5), Color("#77717a"))
	for i in range(-60, 61):
		var x := float(i * 40)
		draw_rect(Rect2(x, 252 + float(abs(i * 13) % 22), 1, 18), Color("#41404b"))
		draw_rect(Rect2(x + 9, 290 + float(abs(i * 7) % 28), 18, 1), Color("#383844"))

	# Dim atmospheric lights
	for i in range(-8, 9):
		var x := float(i * 145 + 35)
		draw_rect(Rect2(x, 65 + float(abs(i * 19) % 55), 3, 3), Color("#b17b58"))
