import 'package:equatable/equatable.dart';

class Todo extends Equatable {
  final int? id;
  final int userId;
  final String description;
  final bool isCompleted;
  final Object _transientIdenty = Object();

  Todo({this.id, required this.userId, required this.description, this.isCompleted = false}) {
    if (id != null && id! <= 0) {
      throw ArgumentError.value(id, "id", "Debe ser positivo");
    }
    if (userId <= 0) {
      throw ArgumentError.value(userId, "userId", "Debe ser positivo");
    }
    if (description.trim().isEmpty) {
      throw ArgumentError.value(description, "description", "No puede estar vacío");
    }
  }

  Todo updateDescription(String newDescription) {
    return Todo(
      id: id,
      userId: userId,
      description: newDescription,
      isCompleted: isCompleted,
    );
  }

  Todo changeCompletionStatus(bool completed) {
    return Todo(
      id: id,
      userId: userId,
      description: description,
      isCompleted: completed,
    );
  }


  @override
  List<Object?> get props {
    return [id ?? _transientIdenty];
  }
}