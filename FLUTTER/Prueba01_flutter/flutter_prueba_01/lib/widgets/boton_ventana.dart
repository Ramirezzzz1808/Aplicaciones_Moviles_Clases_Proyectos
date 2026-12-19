import 'package:flutter/material.dart';

/// Botón verde (activo) o gris (bloqueado si onPressed es null).
class BotonVentana extends StatelessWidget {
  const BotonVentana({super.key, required this.texto, required this.onPressed});

  final String texto;
  final VoidCallback? onPressed;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: double.infinity,
      height: 42,
      child: ElevatedButton(
        onPressed: onPressed,
        style: ElevatedButton.styleFrom(
          backgroundColor: const Color(0xFF92D050),
          foregroundColor: Colors.black,
          disabledBackgroundColor: const Color(0xFF808080),
          disabledForegroundColor: Colors.black,
          shape: const RoundedRectangleBorder(
            borderRadius: BorderRadius.zero,
            side: BorderSide(color: Colors.black, width: 1.2),
          ),
          elevation: 0,
        ),
        child: Text(texto),
      ),
    );
  }
}
