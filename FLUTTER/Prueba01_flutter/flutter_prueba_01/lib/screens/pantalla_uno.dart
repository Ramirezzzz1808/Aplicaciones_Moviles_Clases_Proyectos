import 'package:flutter/material.dart';
import '../datos_app.dart';
import '../widgets/boton_ventana.dart';
import '../widgets/campo_fila.dart';
import 'pantalla_dos.dart';

class PantallaUno extends StatelessWidget {
  const PantallaUno({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        automaticallyImplyLeading: false,
        title: const Text('VENTANA (UNO)'),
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
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  CampoFila(
                    etiqueta: 'Nombres:',
                    controller: DatosApp.p1Nombres,
                    bloqueado: true,
                  ),
                  CampoFila(
                    etiqueta: 'Apellidos:',
                    controller: DatosApp.p1Apellidos,
                    bloqueado: true,
                  ),
                  const SizedBox(height: 20),
                  CampoFila(
                    etiqueta: 'Dividendo:',
                    controller: DatosApp.p1Dividendo,
                    bloqueado: true,
                  ),
                  CampoFila(
                    etiqueta: 'Divisor:',
                    controller: DatosApp.p1Divisor,
                    bloqueado: true,
                  ),
                  const SizedBox(height: 12),
                  CampoFila(
                    etiqueta: 'Parte entera:',
                    controller: DatosApp.p1ParteEntera,
                    bloqueado: true,
                    negrita: true,
                  ),
                  CampoFila(
                    etiqueta: 'Residuo:',
                    controller: DatosApp.p1Residuo,
                    bloqueado: true,
                    negrita: true,
                  ),
                  const SizedBox(height: 12),
                  CampoFila(
                    etiqueta: 'Num. Invertido:',
                    controller: DatosApp.p1NumInvertido,
                    bloqueado: true,
                    negrita: true,
                  ),
                  const SizedBox(height: 40),
                  BotonVentana(
                    texto: 'Siguiente',
                    onPressed: () {
                      Navigator.push<void>(
                        context,
                        MaterialPageRoute<void>(
                          builder: (_) => const PantallaDos(),
                        ),
                      );
                    },
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}
