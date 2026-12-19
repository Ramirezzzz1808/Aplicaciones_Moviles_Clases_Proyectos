import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

/// Datos compartidos entre las 3 pantallas.
///
/// No se usa StatefulWidget ni Provider: los controladores y llaves viven
/// aquí (estáticos) y las pantallas son todas StatelessWidget.
class DatosApp {
  DatosApp._();

  // ---------------- Pantalla UNO (solo lectura) ----------------
  static final TextEditingController p1Nombres = TextEditingController();
  static final TextEditingController p1Apellidos = TextEditingController();
  static final TextEditingController p1Dividendo = TextEditingController();
  static final TextEditingController p1Divisor = TextEditingController();
  static final TextEditingController p1ParteEntera = TextEditingController();
  static final TextEditingController p1Residuo = TextEditingController();
  // Se muestra en la pantalla UNO pero queda vacío (aún sin lógica).
  static final TextEditingController p1NumInvertido = TextEditingController();

  // ---------------- Pantalla DOS ----------------
  static final GlobalKey<FormState> p2FormKey = GlobalKey<FormState>();
  static final TextEditingController p2Nombres = TextEditingController();
  static final TextEditingController p2Apellidos = TextEditingController();
  // Se llenan con lo que devuelve la pantalla TRES (bloqueados).
  static final TextEditingController p2Dividendo = TextEditingController();
  static final TextEditingController p2Divisor = TextEditingController();
  static final TextEditingController p2Numero = TextEditingController();
  // true cuando la pantalla TRES guardó datos válidos -> habilita "Cerrar".
  static final ValueNotifier<bool> p2CerrarHabilitado = ValueNotifier<bool>(
    false,
  );

  // ---------------- Pantalla TRES ----------------
  static final GlobalKey<FormState> p3FormKey = GlobalKey<FormState>();
  // Bloqueados: reflejan lo escrito en la pantalla DOS.
  static final TextEditingController p3Nombres = TextEditingController();
  static final TextEditingController p3Apellidos = TextEditingController();
  // Editables: solo números.
  static final TextEditingController p3Dividendo = TextEditingController();
  static final TextEditingController p3Divisor = TextEditingController();
  static final TextEditingController p3Numero = TextEditingController();

  // ---------------- Formatos y validaciones ----------------
  static const String _letra = r'a-zA-ZáéíóúÁÉÍÓÚñÑüÜ';

  /// Impide escribir algo que no sea letra (con tildes/ñ) o espacio.
  static final List<TextInputFormatter> soloLetras = <TextInputFormatter>[
    FilteringTextInputFormatter.allow(RegExp('[$_letra ]')),
  ];

  /// Impide escribir algo que no sea un dígito.
  static final List<TextInputFormatter> soloNumeros = <TextInputFormatter>[
    FilteringTextInputFormatter.digitsOnly,
  ];

  static String? validarSoloLetras(String? value) {
    final texto = (value ?? '').trim();
    if (texto.isEmpty) {
      return 'Campo obligatorio';
    }
    if (!RegExp('^[$_letra]+( [$_letra]+)*\$').hasMatch(texto)) {
      return 'Solo letras';
    }
    return null;
  }

  static String? validarNumero(String? value) {
    final texto = (value ?? '').trim();
    if (texto.isEmpty) {
      return 'Campo obligatorio';
    }
    if (!RegExp(r'^\d+$').hasMatch(texto)) {
      return 'Solo números';
    }
    return null;
  }

  static String? validarDivisor(String? value) {
    final error = validarNumero(value);
    if (error != null) {
      return error;
    }
    if (BigInt.parse(value!.trim()) == BigInt.zero) {
      return 'No puede ser 0';
    }
    return null;
  }

  // ---------------- Resultado para la pantalla UNO ----------------

  /// Copia a la pantalla UNO: nombre, apellido, dividendo, divisor,
  /// parte entera y residuo de la división.
  static void guardarEnPantallaUno() {
    final dividendo = BigInt.parse(p2Dividendo.text);
    final divisor = BigInt.parse(p2Divisor.text);

    p1Nombres.text = p2Nombres.text.trim();
    p1Apellidos.text = p2Apellidos.text.trim();
    p1Dividendo.text = dividendo.toString();
    p1Divisor.text = divisor.toString();
    p1ParteEntera.text = (dividendo ~/ divisor).toString();
    p1Residuo.text = (dividendo % divisor).toString();
  }
}
