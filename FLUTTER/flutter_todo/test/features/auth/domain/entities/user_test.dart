import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_todo/features/auth/domain/entities/user.dart';

void main() {
  group('User - construcción e invariantes', () {
    test('nuevo usuario tiene ID nulo', () {
      // Arrange (Preparar): definir el correo de entrada.
      final email = 'a@example.com';
      // Act (Actuar): construir el usuario.
      final user = User(email: email);
      // Assert (Comprobar): revisar el ID y el correo.
      expect(user.id, isNull);
      expect(user.email, equals(email));

      print('PRUEBA EXITOSA: El usuario se creó correctamente.');
      print('ID: ${user.id}');
      print('Email: ${user.email}');
    });

    test('rechaza correo vacío', () {
      // Arrange (Preparar): proporcionar un correo inválido.
      final email = '';
      // Act (Actuar): la función aplaza la construcción.
      // Assert (Comprobar): expect verifica el error lanzado.
      expect(() {
        User(email: email);
      }, throwsArgumentError);
    });

    test('rechaza correo de espacios', () {
      // Arrange (Preparar): proporcionar solo espacios.
      final email = '  ';
      // Act (Actuar): aplazar la construcción inválida.
      // Assert (Comprobar): exigir ArgumentError.
      expect(() {
        User(email: email);
      }, throwsArgumentError);
    });

    test('rechaza ID no positivo', () {
      // Arrange (Preparar): incluir dos IDs inválidos.
      for (final id in [0, -1]) {
        // Act (Actuar): aplazar la construcción para cada ID.
        // Assert (Comprobar): exigir ArgumentError en ambos.
        expect(() {
          User(id: id, email: 'a@example.com');
        }, throwsArgumentError);
      }
    });
  });

  group('User - identidad', () {
    test('transitorios con mismo email son diferentes', () {
      // Arrange (Preparar): usar el mismo correo.
      final email = 'a@example.com';
      // Act (Actuar): construir dos usuarios sin ID.
      final a = User(email: email);
      final b = User(email: email);
      // Assert (Comprobar): identidades transitorias distintas.
      expect(a, isNot(equals(b)));
      expect(a, equals(a));
      expect(identical(a, b), isFalse);
    });

    test('persistidos con mismo ID son iguales', () {
      // Arrange (Preparar): elegir un ID persistido común.
      final id = 2;
      // Act (Actuar): construir objetos con distinto correo.
      final a = User(id: id, email: 'a@example.com');
      final b = User(id: id, email: 'b@example.com');
      final c = User(id: id, email: 'c@example.com');
      // Assert (Comprobar): reflexividad, simetría, transitividad y hashCode.
      expect(a, equals(a));
      expect(a, equals(b));
      expect(b, equals(a));
      expect(b, equals(c));
      expect(a, equals(c));
      expect(a.hashCode, equals(b.hashCode));
      final equalityBefore = a == b;
      expect(
        a == b,
        equals(equalityBefore),
      ); // Resultado estable sin mutaciones.
      expect(identical(a, b), isFalse);
    });

    test('persistidos con distintos IDs son diferentes', () {
      // Arrange (Preparar): elegir IDs persistidos distintos.
      final firstId = 2;
      final secondId = 3;
      // Act (Actuar): construir los usuarios que se compararán.
      final a = User(id: firstId, email: 'a@example.com');
      final b = User(id: secondId, email: 'a@example.com');
      // Assert (Comprobar): IDs diferentes implican desigualdad.
      expect(a, isNot(equals(b)));
    });
  });
}