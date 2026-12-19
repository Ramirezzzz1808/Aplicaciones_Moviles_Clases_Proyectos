import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_todo/features/todos/domain/entities/todo.dart';

void main() {
  group('Todo - construcción e invariantes', () {
    test('nuevo: ID nulo y pendiente', () {
      // Arrange (Preparar): definir propietario y descripción.
      final userId = 1;
      final description = 'Leer';
      // Act (Actuar): construir una tarea nueva.
      final todo = Todo(userId: userId, description: description);
      // Assert (Comprobar): verificar ID, estado y propietario.
      expect(todo.id, isNull);
      expect(todo.isCompleted, isFalse);
      expect(todo.userId, equals(userId));
      
    });

    test('permite estado inicial completado', () {
      // Arrange (Preparar): establecer un estado inicial true.
      final completed = true;
      // Act (Actuar): construir la tarea con ese estado.
      final todo = Todo(userId: 1, description: 'Leer', isCompleted: completed);
      // Assert (Comprobar): conservar el estado recibido.
      expect(todo.isCompleted, isTrue);
    });

    test('rechaza descripción vacía', () {
      // Arrange (Preparar): definir descripción inválida.
      final description = '';
      // Act (Actuar): posponer la construcción inválida.
      // Assert (Comprobar): exigir ArgumentError.
      expect(() {
        Todo(userId: 1, description: description);
      }, throwsArgumentError);
    });

    test('rechaza descripción de espacios', () {
      // Arrange (Preparar): definir texto sin contenido.
      final description = '  ';
      // Act (Actuar): posponer la construcción inválida.
      // Assert (Comprobar): exigir ArgumentError.
      expect(() {
        Todo(userId: 1, description: description);
      }, throwsArgumentError);
    });

    test('rechaza propietario no positivo', () {
      // Arrange (Preparar): probar cero y número negativo.
      for (final userId in [0, -1]) {
        // Act (Actuar): posponer la construcción inválida.
        // Assert (Comprobar): exigir ArgumentError por cada ID.
        expect(() {
          Todo(userId: userId, description: 'Leer');
        }, throwsArgumentError);
      }
    });

    test('rechaza ID no positivo', () {
      // Arrange (Preparar): probar IDs de tarea inválidos.
      for (final id in [0, -1]) {
        // Act (Actuar): posponer la construcción inválida.
        // Assert (Comprobar): exigir ArgumentError por cada ID.
        expect(() {
          Todo(id: id, userId: 1, description: 'Leer');
        }, throwsArgumentError);
      }
    });
  });

  group('Todo - identidad', () {
    test('transitorias con mismos datos son diferentes', () {
      // Arrange (Preparar): definir datos compartidos.
      final description = 'Leer';
      // Act (Actuar): construir dos tareas sin ID.
      final a = Todo(userId: 1, description: description);
      final b = Todo(userId: 1, description: description);
      // Assert (Comprobar): identidades transitorias distintas.
      expect(a, isNot(equals(b)));
      expect(a, equals(a));
    });

    test('persistidas con mismo ID son iguales aunque cambie estado', () {
      // Arrange (Preparar): fijar el identificador persistido.
      final id = 3;
      // Act (Actuar): crear dos versiones del mismo registro.
      final a = Todo(id: id, userId: 1, description: 'A');
      final b = Todo(id: id, userId: 1, description: 'B', isCompleted: true);
      final c = Todo(id: id, userId: 1, description: 'C');
      // Assert (Comprobar): simetría, transitividad y hashCode.
      expect(a, equals(b));
      expect(b, equals(a));
      expect(b, equals(c));
      expect(a, equals(c));
      expect(a.hashCode, equals(b.hashCode));
    });

    test('persistidas con distinto ID son diferentes', () {
      // Arrange (Preparar): definir identificadores distintos.
      final firstId = 3;
      final secondId = 4;
      // Act (Actuar): construir dos tareas persistidas.
      final a = Todo(id: firstId, userId: 1, description: 'A');
      final b = Todo(id: secondId, userId: 1, description: 'A');
      // Assert (Comprobar): comparar por identidad persistida.
      expect(a, isNot(equals(b)));
    });
  });

  group('Todo - comportamiento inmutable', () {
    test('edición conserva original, ID, propietario y estado', () {
      // Arrange (Preparar): construir la tarea original.
      final a = Todo(id: 3, userId: 2, description: 'A', isCompleted: true);
      // Act (Actuar): obtener otra tarea con nueva descripción.
      final b = a.updateDescription('B');
      // Assert (Comprobar): revisar conservación y nueva instancia.
      expect(a.description, equals('A'));
      expect(b.description, equals('B'));
      expect(b.id, equals(3));
      expect(b.userId, equals(2));
      expect(b.isCompleted, isTrue);
      expect(identical(a, b), isFalse);
      expect(a, equals(b));
    });

    test('cambio de estado conserva original y demás atributos', () {
      // Arrange (Preparar): construir una tarea pendiente.
      final a = Todo(id: 3, userId: 2, description: 'A');
      // Act (Actuar): obtener una tarea completada.
      final b = a.changeCompletionStatus(true);
      final c = b.changeCompletionStatus(false);
      // Assert (Comprobar): verificar ambos sentidos sin mutar originales.
      expect(a.isCompleted, isFalse);
      expect(b.isCompleted, isTrue);
      expect(c.isCompleted, isFalse);
      expect(identical(b, c), isFalse);
      expect(b.description, equals('A'));
      expect(b.id, equals(3));
      expect(b.userId, equals(2));
      expect(identical(a, b), isFalse);
    });

    test('edición inválida falla sin alterar original', () {
      // Arrange (Preparar): construir una tarea válida.
      final a = Todo(id: 3, userId: 2, description: 'A');
      // Act (Actuar): posponer el cambio inválido.
      // Assert (Comprobar): verificar excepción y estado original.
      expect(() {
        a.updateDescription('  ');
      }, throwsArgumentError);
      expect(a.description, equals('A'));
    });

    test('edición de transitoria produce otra instancia e identidad', () {
      // Arrange (Preparar): crear una tarea sin ID.
      final a = Todo(userId: 2, description: 'A');
      // Act (Actuar): actualizar mediante una copia.
      final b = a.updateDescription('B');
      // Assert (Comprobar): comprobar identidades y valores.
      expect(a, isNot(equals(b)));
      expect(identical(a, b), isFalse);
      expect(a.description, equals('A'));
      expect(b.description, equals('B'));
      expect(a.id, isNull);
      expect(b.id, isNull);
    });
  });
}
