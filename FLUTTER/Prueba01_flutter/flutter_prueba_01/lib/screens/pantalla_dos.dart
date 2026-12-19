import 'package:flutter/material.dart';
import '../datos_app.dart';
import '../widgets/boton_ventana.dart';
import '../widgets/campo_fila.dart';
import 'pantalla_tres.dart';


class PantallaDos extends StatelessWidget {
  const PantallaDos({super.key});

  Future<void> _siguiente(BuildContext context) async {
    if (!(DatosApp.p2FormKey.currentState?.validate() ?? false)) {
      return;
    }
    // Los datos de la pantalla DOS pasan a la pantalla TRES.
    DatosApp.p3Nombres.text = DatosApp.p2Nombres.text.trim();
    DatosApp.p3Apellidos.text = DatosApp.p2Apellidos.text.trim();

    await Navigator.push<void>(
      context,
      MaterialPageRoute<void>(builder: (_) => const PantallaTres()),
    );
  }

  void _cerrar(BuildContext context) {
    if (!(DatosApp.p2FormKey.currentState?.validate() ?? false)) {
      return;
    }
    // Se copian a la pantalla UNO solo los datos que ella muestra.
    DatosApp.guardarEnPantallaUno();
    Navigator.pop(context);
  }
  

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        automaticallyImplyLeading: false,
        title: const Text('VENTANA (DOS)'),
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
                key: DatosApp.p2FormKey,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    CampoFila(
                      etiqueta: 'Nombres:',
                      controller: DatosApp.p2Nombres,
                      validator: DatosApp.validarSoloLetras,
                      inputFormatters: DatosApp.soloLetras,
                      textCapitalization: TextCapitalization.words,
                    ),
                    CampoFila(
                      etiqueta: 'Apellidos:',
                      controller: DatosApp.p2Apellidos,
                      validator: DatosApp.validarSoloLetras,
                      inputFormatters: DatosApp.soloLetras,
                      textCapitalization: TextCapitalization.words,
                    ),
                    const SizedBox(height: 30),
                    CampoFila(
                      etiqueta: 'Dividendo:',
                      controller: DatosApp.p2Dividendo,
                      bloqueado: true,
                    ),
                    CampoFila(
                      etiqueta: 'Divisor:',
                      controller: DatosApp.p2Divisor,
                      bloqueado: true,
                    ),
                    const SizedBox(height: 12),
                    CampoFila(
                      etiqueta: 'Número:',
                      controller: DatosApp.p2Numero,
                      bloqueado: true,
                    ),
                    const SizedBox(height: 68),
                    BotonVentana(
                      texto: 'Siguiente',
                      onPressed: () => _siguiente(context),
                    ),
                    const SizedBox(height: 12),
                    // Cerrar: se habilita cuando la pantalla TRES guardó
                    // datos válidos.
                    ValueListenableBuilder<bool>(
                      valueListenable: DatosApp.p2CerrarHabilitado,
                      builder: (context, habilitado, _) {
                        return BotonVentana(
                          texto: 'Cerrar',
                          onPressed: habilitado ? () => _cerrar(context) : null,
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
