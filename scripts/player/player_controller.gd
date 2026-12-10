extends CharacterBody2D
class_name DarkfallPlayer

@export var move_speed: float = 180.0
@export var jump_velocity: float = -360.0
@export var dodge_speed: float = 340.0
@export var attack_duration: float = 0.22

var gravity: float = float(ProjectSettings.get_setting("physics/2d/default_gravity"))
var attack_time_left: float = 0.0
var dodge_time_left: float = 0.0
var facing: int = 1

@onready var visual: Node2D = $Visual


func _ready() -> void:
	_setup_input()
	add_to_group("player")


func _physics_process(delta: float) -> void:
	if not is_on_floor():
		velocity.y += gravity * delta

	var direction := Input.get_axis("move_left", "move_right")

	if attack_time_left > 0.0:
		attack_time_left = maxf(attack_time_left - delta, 0.0)
		velocity.x = move_toward(velocity.x, 0.0, move_speed * 9.0 * delta)
	else:
		velocity.x = direction * move_speed

	if dodge_time_left > 0.0:
		dodge_time_left = maxf(dodge_time_left - delta, 0.0)
		velocity.x = facing * dodge_speed

	if direction != 0.0:
		facing = 1 if direction > 0.0 else -1
		visual.scale.x = float(facing)

	if Input.is_action_just_pressed("jump") and is_on_floor():
		velocity.y = jump_velocity

	if Input.is_action_just_pressed("attack") and attack_time_left <= 0.0:
		attack_time_left = attack_duration
		visual.set("is_attacking", true)

	if Input.is_action_just_pressed("attack") and attack_time_left <= 0.0:
		attack_time_left = attack_duration

	if Input.is_action_just_pressed("dodge") and dodge_time_left <= 0.0:
		dodge_time_left = 0.16
		velocity.x = facing * dodge_speed

	if attack_time_left <= 0.0:
		visual.set("is_attacking", false)

	move_and_slide()

	visual.set("is_running", absf(direction) > 0.1 and is_on_floor())
	visual.set("is_airborne", not is_on_floor())


func _setup_input() -> void:
	_add_key_action("move_left", [KEY_A, KEY_LEFT])
	_add_key_action("move_right", [KEY_D, KEY_RIGHT])
	_add_key_action("jump", [KEY_SPACE, KEY_W, KEY_UP])
	_add_key_action("attack", [KEY_J, KEY_Z])
	_add_key_action("dodge", [KEY_K, KEY_X])


func _add_key_action(action_name: String, key_codes: Array[int]) -> void:
	if not InputMap.has_action(action_name):
		InputMap.add_action(action_name)

	if not InputMap.action_get_events(action_name).is_empty():
		return

	for key_code in key_codes:
		var event := InputEventKey.new()
		event.physical_keycode = key_code
		InputMap.action_add_event(action_name, event)
