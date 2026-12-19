import 'package:flutter/material.dart';
import 'package:payment_flow/ui/components/payment_type.dart'; // Importamos el componente

class PaymentMethodScreen extends StatefulWidget {
  const PaymentMethodScreen({super.key});

  @override
  State<PaymentMethodScreen> createState() => _PaymentMethodState();
}

class _PaymentMethodState extends State<PaymentMethodScreen> {
  PaymentMethod paymentSelected = PaymentMethod.crediCard;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        leading: IconButton(
          icon: const Icon(Icons.arrow_back),
          onPressed: () {},
        ),
      ),
      // Padding ajustado según el Paso 52 del PDF 005
      body: Padding(
        padding: const EdgeInsets.only(left: 30, right: 30, top: 10),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: <Widget>[
            const Text(
              'Payment method',
              style: TextStyle(
                fontSize: 18,
                fontWeight: FontWeight.bold,
                color: Color(0xff1A1A1A),
              ),
            ),
            const Text(
              'Select one of the payment methods',
              style: TextStyle(fontSize: 12, color: Color(0xff6C738A)),
            ),
            const SizedBox(height: 20),

            // 1. Tarjeta de Crédito
            PaymentMethodWidget(
              icon: const Icon(
                Icons.credit_card, // Icono Material nativo
                color: Color(0xffCCB375),
              ),
              title: 'Credit Card',
              subTitle: 'Pay with MasterCard, Visa or Visa',
              value: PaymentMethod.crediCard,
              selectedValue: paymentSelected,
              paymentCallBack: _onPaymentChange,
            ),

            // 2. Transferencia Bancaria
            PaymentMethodWidget(
              icon: const Icon(
                Icons.account_balance, // Icono Material nativo
                color: Color(0xff00A7D9),
              ),
              title: 'Internet Banking',
              subTitle: 'Pay directly from your bank account',
              value: PaymentMethod.bank,
              selectedValue: paymentSelected,
              paymentCallBack: _onPaymentChange,
            ),

            // 3. PayPal
            PaymentMethodWidget(
              icon: const Icon(
                Icons.payment, // Icono Material nativo
                color: Color(0xff0D47A1),
              ),
              title: 'PayPal',
              subTitle: 'Faster & safer way to send money',
              value: PaymentMethod.paypal,
              selectedValue: paymentSelected,
              paymentCallBack: _onPaymentChange,
            ),

            // 4. Bitcoin
            PaymentMethodWidget(
              icon: const Icon(
                Icons.currency_bitcoin, // Icono Material nativo
                color: Color(0xff000000),
              ),
              title: 'Bitcoin Wallet',
              subTitle: 'Send the amount in our Bitcoin wallet',
              value: PaymentMethod.bitcoin,
              selectedValue: paymentSelected,
              paymentCallBack: _onPaymentChange,
            ),
          ],
        ),
      ),
      // BOTÓN "SIGUIENTE" EN LA PARTE INFERIOR (PDF 006 - Paso 9 y 10)
      floatingActionButton: ElevatedButton(
        onPressed: () {
          // Navegamos a la nueva ruta
          Navigator.pushNamed(context, '/payment_details');
        },
        child: const Text('SIGUIENTE'),
      ),
      floatingActionButtonLocation: FloatingActionButtonLocation.centerFloat,
    );
  }

  // Método para evitar repetir setState en las 4 opciones (PDF 005 - Paso 46)
  void _onPaymentChange(PaymentMethod value) {
    setState(() {
      paymentSelected = value;
    });
  }
}
