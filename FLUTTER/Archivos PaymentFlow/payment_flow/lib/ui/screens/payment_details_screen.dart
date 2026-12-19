import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:mask_text_input_formatter/mask_text_input_formatter.dart';

import 'successful_screen.dart';

class PaymentDetailsScreen extends StatefulWidget {
  const PaymentDetailsScreen({super.key});

  @override
  State<PaymentDetailsScreen> createState() => _PaymentDetailsScreenState();
}

class _PaymentDetailsScreenState extends State<PaymentDetailsScreen> {
  final formKey = GlobalKey<FormState>();

  // Variables para guardar el estado de los inputs
  String name = '';
  String cardNumber = '';
  String expiryDate = '';
  String cvvCode = '';
  bool savedCard = false;

  // FocusNodes para navegar entre campos
  late FocusNode cardNumberFocus;
  late FocusNode expiryDateFocus;
  late FocusNode cvvCodeFocus;

  @override
  void initState() {
    super.initState();
    cardNumberFocus = FocusNode();
    expiryDateFocus = FocusNode();
    cvvCodeFocus = FocusNode();
  }

  @override
  void dispose() {
    cardNumberFocus.dispose();
    expiryDateFocus.dispose();
    cvvCodeFocus.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(),
      body: Form(
        key: formKey,
        child: Padding(
          padding: const EdgeInsets.only(left: 30, right: 30),
          child: ListView(
            children: <Widget>[
              const Text(
                'Payment Details',
                style: TextStyle(
                  fontSize: 18,
                  fontWeight: FontWeight.bold,
                  color: Color(0xff1A1A1A),
                ),
              ),
              const SizedBox(height: 20),

              // --- Fila de progreso ---
              Row(
                children: <Widget>[
                  const Icon(
                    Icons.location_on,
                    size: 20,
                    color: Color(0xFF34495E),
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: Container(
                      height: 4,
                      decoration: BoxDecoration(
                        borderRadius: BorderRadius.circular(20),
                        color: const Color(0xFF34495E),
                      ),
                    ),
                  ),
                  const SizedBox(width: 10),
                  const Icon(
                    Icons.credit_card,
                    size: 20,
                    color: Color(0xFF34495E),
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: Container(
                      height: 4,
                      decoration: BoxDecoration(
                        borderRadius: BorderRadius.circular(20),
                        color: const Color(0xFF707070),
                      ),
                    ),
                  ),
                  const SizedBox(width: 10),
                  Image.asset('assets/check_mark.png', width: 20),
                ],
              ),
              const SizedBox(height: 15),

              // --- Imagen de la tarjeta ---
              Image.asset('assets/card_persons.png', height: 125),
              const SizedBox(height: 15),

              // --- Texto de instrucción ---
              const Text(
                'Enter your credit card details',
                style: TextStyle(
                  fontWeight: FontWeight.w300,
                  fontSize: 15,
                  color: Color(0xFF6C738A),
                ),
              ),
              const SizedBox(height: 15),

              // --- 1. Nombre del titular ---
              TextFormField(
                style: const TextStyle(color: Colors.black, fontSize: 12),
                decoration: const CustomInputDecoration('Cardholder Name'),
                validator: (value) {
                  if (value == null || value.isEmpty) {
                    return 'Enter your name';
                  }
                  return null;
                },
                onSaved: (value) {
                  name = value!;
                },
                onEditingComplete: () => requestFocus(cardNumberFocus),
                textInputAction: TextInputAction.next,
              ),
              const SizedBox(height: 10),

              // --- 2. Número de tarjeta ---
              TextFormField(
                style: const TextStyle(color: Colors.black, fontSize: 12),
                decoration: const CustomInputDecoration('Card Number'),
                validator: (value) {
                  if (value == null || value.isEmpty) {
                    return 'Enter your card number';
                  }
                  return null;
                },
                onSaved: (value) {
                  cardNumber = value!;
                },
                inputFormatters: <TextInputFormatter>[
                  MaskTextInputFormatter(mask: '####-####-####-####'),
                ],
                keyboardType: TextInputType.number,
                focusNode: cardNumberFocus,
                textInputAction: TextInputAction.next,
                onEditingComplete: () => requestFocus(expiryDateFocus),
              ),
              const SizedBox(height: 10),

              // --- 3. Fila para Expiry Date y CVV ---
              Row(
                children: <Widget>[
                  Expanded(
                    flex: 3,
                    child: TextFormField(
                      style: const TextStyle(color: Colors.black, fontSize: 12),
                      decoration: const CustomInputDecoration('Expiry Date'),
                      validator: (value) {
                        if (value == null || value.isEmpty) {
                          return 'Enter expiry date';
                        }
                        return null;
                      },
                      onSaved: (value) {
                        expiryDate = value!;
                      },
                      inputFormatters: <TextInputFormatter>[
                        MaskTextInputFormatter(mask: '##/##'),
                      ],
                      keyboardType: TextInputType.datetime,
                      focusNode: expiryDateFocus,
                      onEditingComplete: () => requestFocus(cvvCodeFocus),
                    ),
                  ),
                  const SizedBox(width: 20),
                  Expanded(
                    flex: 2,
                    child: TextFormField(
                      style: const TextStyle(color: Colors.black, fontSize: 12),
                      decoration: const CustomInputDecoration('CVV'),
                      validator: (value) {
                        if (value == null || value.isEmpty) {
                          return 'Enter CVV';
                        }
                        return null;
                      },
                      onSaved: (value) {
                        cvvCode = value!;
                      },
                      inputFormatters: <TextInputFormatter>[
                        FilteringTextInputFormatter.digitsOnly,
                        LengthLimitingTextInputFormatter(3),
                      ],
                      keyboardType: TextInputType.number,
                      focusNode: cvvCodeFocus,
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 10),

              // --- 4. Checkbox para guardar tarjeta ---
              InkWell(
                onTap: () {
                  setState(() {
                    savedCard = !savedCard;
                  });
                },
                child: Row(
                  children: <Widget>[
                    Checkbox(
                      value: savedCard,
                      onChanged: (value) {
                        setState(() {
                          savedCard = value!;
                        });
                      },
                    ),
                    const Expanded(
                      child: Text(
                        'Save this card for future payments ?',
                        style: TextStyle(
                          fontSize: 12,
                          color: Color(0xFF6C738A),
                        ),
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 10),

              // --- 5. Botón CONFIRM PAYMENT ---
              ElevatedButton(
                onPressed: () {
                  showSuccessful(context);
                },
                style: ElevatedButton.styleFrom(
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(25),
                  ),
                ),
                child: const Text('CONFIRM PAYMENT'),
              ),
              const SizedBox(height: 30),
            ],
          ),
        ),
      ),
    );
  }

  // Método para mover el foco entre campos
  void requestFocus(FocusNode focusNode) {
    FocusScope.of(context).requestFocus(focusNode);
  }

  // Método que valida y navega
  void showSuccessful(BuildContext context) {
    if (formKey.currentState!.validate()) {
      formKey.currentState!.save();

      // Creamos el objeto con los argumentos
      MyArguments myArguments = MyArguments(
        name: name,
        cardNumber: cardNumber,
        expiryDate: expiryDate,
        cvvCode: cvvCode,
        savedCard: savedCard,
      );

      Navigator.pushNamedAndRemoveUntil(
        context,
        '/payment_successful',
        ModalRoute.withName('/payment_successful'),
        arguments: myArguments, // <-- Pasamos los argumentos
      );
    }
  }
}

// --- Clase personalizada para reutilizar la decoración de los TextFormField ---
class CustomInputDecoration extends InputDecoration {
  final String inputText;

  const CustomInputDecoration(this.inputText)
    : super(
        fillColor: const Color(0xFFF5F5F5),
        filled: true,
        hintText: inputText,
        hintStyle: const TextStyle(color: Color(0xFFBDBDBD), fontSize: 12),
        border: const OutlineInputBorder(
          borderRadius: BorderRadius.all(Radius.circular(25)),
          borderSide: BorderSide.none,
        ),
        contentPadding: const EdgeInsets.all(15),
      );
}
