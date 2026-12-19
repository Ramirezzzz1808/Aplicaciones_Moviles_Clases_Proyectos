import 'package:flutter/material.dart';

class SuccessfulScreen extends StatelessWidget {
  const SuccessfulScreen({super.key});

  @override
  Widget build(BuildContext context) {
    // Recuperamos los argumentos enviados desde PaymentDetailsScreen
    final args = ModalRoute.of(context)?.settings.arguments;

    // Imprimimos en consola para verificar que los datos llegaron (opcional)
    if (args != null) {
      print('Argumentos recibidos: $args');
    }

    return Scaffold(
      body: Column(
        children: [
          // 1. Contenedor superior con la imagen de la mujer
          Container(
            height: 300,
            width: double.infinity,
            decoration: const BoxDecoration(
              color: Color(0xFF34495E),
              borderRadius: BorderRadius.only(
                bottomLeft: Radius.circular(60),
                bottomRight: Radius.circular(60),
              ),
            ),
            child: Center(
              child: Image.asset(
                'assets/woman.png',
                height: 200,
              ),
            ),
          ),
          const SizedBox(height: 30),

          // 2. Imagen del check verde
          Image.asset('assets/done.png', height: 60),
          const SizedBox(height: 30),

          // 3. Texto de agradecimiento
          const Text(
            'Thanks for Buying',
            style: TextStyle(
              color: Color(0xFF34495E),
              fontSize: 15,
              fontWeight: FontWeight.w300,
            ),
          ),
          const SizedBox(height: 10),

          // 4. Texto secundario
          const Text(
            'Your order will be shipped in\n2-4 international days',
            style: TextStyle(
              color: Colors.black,
              fontSize: 12,
              fontWeight: FontWeight.w300,
            ),
            textAlign: TextAlign.center,
          ),
        ],
      ),
      
      // 5. Botón flotante
      floatingActionButton: ElevatedButton(
        onPressed: () {
          _doNothing(context);
        },
        style: ElevatedButton.styleFrom(
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(25),
          ),
        ),
        child: const Text('CONTINUE SHOPPING'),
      ),
      floatingActionButtonLocation: FloatingActionButtonLocation.centerFloat,
    );
  }

  // Método que no hace nada (por ahora)
  void _doNothing(BuildContext context) {
    // Aquí podrías navegar a la pantalla de inicio si quisieras
  }
}

// Clase para pasar los argumentos entre pantallas
class MyArguments {
  final String name;
  final String cardNumber;
  final String expiryDate;
  final String cvvCode;
  final bool savedCard;

  MyArguments({
    required this.name,
    required this.cardNumber,
    required this.expiryDate,
    required this.cvvCode,
    required this.savedCard,
  });

  @override
  String toString() {
    return 'Name: $name, Card Number: $cardNumber, Expiry: $expiryDate, CVV: $cvvCode, Saved: $savedCard';
  }
}