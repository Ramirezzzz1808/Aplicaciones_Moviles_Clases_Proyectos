import 'package:flutter/material.dart';
import '../datos_app.dart';
import '../widgets/boton_ventana.dart';
import '../widgets/campo_fila.dart';

class PantallaTres extends StatelessWidget {
  const PantallaTres({super.key});

  /// true cuando los tres campos numéricos son válidos.
  static bool _todoCorrecto() {
    return DatosApp.validarNumero(DatosApp.p3Dividendo.text) == null &&
        DatosApp.validarDivisor(DatosApp.p3Divisor.text) == null &&
        DatosApp.validarNumero(DatosApp.p3Numero.text) == null;
  }

  void _cerrar(BuildContext context) {
    if (!(DatosApp.p3FormKey.currentState?.validate() ?? false)) {
      return;
    }
    // Se devuelven los datos a la pantalla DOS y se habilita su "Cerrar".
    DatosApp.p2Dividendo.text = DatosApp.p3Dividendo.text.trim();
    DatosApp.p2Divisor.text = DatosApp.p3Divisor.text.trim();
    DatosApp.p2Numero.text = DatosApp.p3Numero.text.trim();
    DatosApp.p2CerrarHabilitado.value = true;
    Navigator.pop(context);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        automaticallyImplyLeading: false,
        title: const Text('VENTANA (TRES)'),
      ),
      body: SafeArea(
        child: Center(
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(16),
            child: Container(
              width: 360,
              padding: const EdgeInsets.fromLTRB(22, 24, 22, 28),
              decoration: BoxDecoration(
                border: Border.all(color: Colors.black, width: 1.5),
              ),
              child: Form(
                key: DatosApp.p3FormKey,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    const SizedBox(height: 12),
                    CampoFila(
                      etiqueta: 'Nombres:',
                      controller: DatosApp.p3Nombres,
                      bloqueado: true,
                    ),
                    CampoFila(
                      etiqueta: 'Apellidos:',
                      controller: DatosApp.p3Apellidos,
                      bloqueado: true,
                    ),
                    const SizedBox(height: 22),
                    CampoFila(
                      etiqueta: 'Dividendo:',
                      controller: DatosApp.p3Dividendo,
                      validator: DatosApp.validarNumero,
                      inputFormatters: DatosApp.soloNumeros,
                      keyboardType: TextInputType.number,
                    ),
                    CampoFila(
                      etiqueta: 'Divisor:',
                      controller: DatosApp.p3Divisor,
                      validator: DatosApp.validarDivisor,
                      inputFormatters: DatosApp.soloNumeros,
                      keyboardType: TextInputType.number,
                    ),
                    const SizedBox(height: 12),
                    CampoFila(
                      etiqueta: 'Número:',
                      controller: DatosApp.p3Numero,
                      validator: DatosApp.validarNumero,
                      inputFormatters: DatosApp.soloNumeros,
                      keyboardType: TextInputType.number,
                    ),
                    const SizedBox(height: 90),
                    // Cerrar: habilitado solo si todo está correcto.
                    ListenableBuilder(
                      listenable: Listenable.merge(<Listenable>[
                        DatosApp.p3Dividendo,
                        DatosApp.p3Divisor,
                        DatosApp.p3Numero,
                      ]),
                      builder: (context, _) {
                        return BotonVentana(
                          texto: 'Cerrar',
                          onPressed:
                              _todoCorrecto() ? () => _cerrar(context) : null,
                        );
                      },
                    ),
                  ],
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}
