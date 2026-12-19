import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

class CampoFila extends StatelessWidget {
  const CampoFila({
    super.key,
    required this.etiqueta,
    required this.controller,
    this.bloqueado = false,
    this.negrita = false,
    this.validator,
    this.inputFormatters,
    this.keyboardType,
    this.textCapitalization = TextCapitalization.none,
  });

  final String etiqueta;
  final TextEditingController controller;
  final bool bloqueado;
  final bool negrita;
  final String? Function(String?)? validator;
  final List<TextInputFormatter>? inputFormatters;
  final TextInputType? keyboardType;
  final TextCapitalization textCapitalization;
  
  @override
  Widget build(BuildContext context) {
    final campo = TextFormField(
      controller: controller,
      readOnly: bloqueado,
      showCursor: bloqueado ? false : null,
      enableInteractiveSelection: !bloqueado,
      validator: bloqueado ? null : validator,
      inputFormatters: bloqueado ? null : inputFormatters,
      keyboardType: keyboardType,
      textCapitalization: textCapitalization,
      autovalidateMode: AutovalidateMode.onUserInteraction,
      style: const TextStyle(fontSize: 14),
      decoration: InputDecoration(
        isDense: true,
        contentPadding: const EdgeInsets.symmetric(horizontal: 8, vertical: 10),
        filled: true,
        fillColor: bloqueado ? const Color(0xFFBDBDBD) : Colors.white,
        enabledBorder: const OutlineInputBorder(
          borderSide: BorderSide(color: Colors.black, width: 1.2),
          borderRadius: BorderRadius.zero,
        ),
        focusedBorder: const OutlineInputBorder(
          borderSide: BorderSide(color: Colors.black, width: 1.5),
          borderRadius: BorderRadius.zero,
        ),
      ),
    );

    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 5),
      child: Row(
        children: [
          Expanded(
            flex: 5,
            child: Text(
              etiqueta,
              style: TextStyle(
                fontSize: 14,
                fontWeight: negrita ? FontWeight.bold : FontWeight.normal,
              ),
            ),
          ),
          Expanded(
            flex: 4,
            // Los campos bloqueados mantienen 40 de alto; los editables
            child: bloqueado ? SizedBox(height: 40, child: campo) : campo,
          ),
        ],
      ),
    );
  }
}
