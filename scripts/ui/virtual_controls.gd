extends Control

var finger_actions: Dictionary = {}


func _ready() -> void:
	mouse_filter = Control.MOUSE_FILTER_IGNORE
	set_process_input(true)


func _draw() -> void:
	if not OS.has_feature("mobile"):
		return

	var view_size := get_viewport_rect().size
	var base_y := view_size.y - 62.0

	_draw_button(Vector2(62, base_y), 27, "◀")
	_draw_button(Vector2(132, base_y), 27, "▶")
	_draw_button(Vector2(view_size.x - 132, base_y - 5), 27, "ATK")
	_draw_button(Vector2(view_size.x - 66, base_y - 42), 25, "JMP")
	_draw_button(Vector2(view_size.x - 66, base_y + 32), 25, "DODGE")


func _draw_button(center: Vector2, radius: float, label: String) -> void:
	draw_circle(center, radius, Color(0.12, 0.14, 0.2, 0.62))
	draw_arc(center, radius, 0.0, TAU, 32, Color(0.75, 0.72, 0.78, 0.75), 2.0)
	draw_string(ThemeDB.fallback_font, center + Vector2(-14, 5), label, HORIZONTAL_ALIGNMENT_CENTER, 30, 11, Color("#f0e9df"))


func _input(event: InputEvent) -> void:
	if not OS.has_feature("mobile"):
		return

	if event is InputEventScreenTouch:
		if event.pressed:
			_assign_finger(event.index, event.position)
		else:
			_release_finger(event.index)
	elif event is InputEventScreenDrag:
		_assign_finger(event.index, event.position)


func _assign_finger(index: int, position: Vector2) -> void:
	var action := _action_at(position)
	var previous: String = finger_actions.get(index, "")

	if previous == action:
		return

	if previous != "":
		Input.action_release(previous)

	if action == "":
		finger_actions.erase(index)
	else:
		finger_actions[index] = action
		Input.action_press(action)


func _release_finger(index: int) -> void:
	var previous: String = finger_actions.get(index, "")
	if previous != "":
		Input.action_release(previous)
	finger_actions.erase(index)


func _action_at(position: Vector2) -> String:
	var view_size := get_viewport_rect().size
	var base_y := view_size.y - 62.0

	if position.y < view_size.y * 0.55:
		return ""

	if position.x < 100.0:
		return "move_left"
	if position.x < 180.0:
		return "move_right"

	if position.x > view_size.x - 105.0:
		if position.y < base_y - 12.0:
			return "jump"
		return "dodge"

	if position.x > view_size.x - 180.0:
		return "attack"

	return ""
