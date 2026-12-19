import 'package:flutter/material.dart';

//import 'package:font_awesome_flutter/font_awesome_flutter.dart';

// Enumeración de los métodos de pago
enum PaymentMethod { crediCard, bank, paypal, bitcoin }

// Tipo de función para el callback
typedef PaymentCallBack = Function(PaymentMethod value);

class PaymentMethodWidget extends StatelessWidget {
  final Widget icon;
  final String title;
  final String subTitle;
  final PaymentMethod value;
  final PaymentMethod selectedValue;
  final PaymentCallBack paymentCallBack;

  const PaymentMethodWidget({
    super.key,
    required this.icon,
    required this.title,
    required this.subTitle,
    required this.value,
    required this.selectedValue,
    required this.paymentCallBack,
  });

  @override
  Widget build(BuildContext context) {
    // Wrap with Container para el margen inferior (Paso 30 y 31 del PDF 005)
    return Container(
      margin: const EdgeInsets.only(bottom: 15),
      child: InkWell(
        onTap: _onTap,
        child: Row(
          children: <Widget>[
            // Wrap with Padding para el botón de radio (Paso 27-29 del PDF 005)
            Padding(
              padding: const EdgeInsets.only(left: 12, right: 12),
              child: getWidgetState(),
            ),
            // Expanded para que el contenedor ocupe el resto del ancho (Paso 8 del PDF 005)
            Expanded(
              child: Container(
                padding: const EdgeInsets.all(20), // Paso 22 del PDF 005
                decoration: BoxDecoration(
                  color: const Color(0xffFBFBFB),
                  borderRadius: BorderRadius.circular(25),
                ),
                child: Row(
                  mainAxisSize: MainAxisSize.min,
                  children: <Widget>[
                    icon,
                    const SizedBox(width: 15), // Espacio entre icono y texto
                    // Expanded para el texto (Paso 18 del PDF 005)
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: <Widget>[
                          Text(
                            title,
                            style: const TextStyle(
                              color: Color(0xff000000),
                              fontSize: 13,
                            ),
                          ),
                          Text(
                            subTitle,
                            style: const TextStyle(
                              color: Color(0xff6C738A),
                              fontSize: 10,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget getWidgetState() {
    if (value == selectedValue) {
      return const Icon(
        Icons.check_circle, // Icono de Material
        color: Colors.green,
        size: 21,
      );
    } else {
      return Container(
        margin: const EdgeInsets.only(left: 1),
        decoration: BoxDecoration(
          shape: BoxShape.circle,
          border: Border.all(color: Colors.grey, width: 2),
        ),
        height: 20,
        width: 20,
      );
    }
  }

  void _onTap() {
    paymentCallBack(value);
  }
}
