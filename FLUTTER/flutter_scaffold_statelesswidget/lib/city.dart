  import 'package:flutter/material.dart';
  
  //Widgets personalizado
  class City extends StatelessWidget {
    const City({super.key, required this.newCity});
    //final string newCity = 'Ambato';
    final String newCity;

    @override
    Widget build(BuildContext context) {
      return GestureDetector(
        child: Card(child: Center(child: Text(newCity))),
        onTap: () {
          print('Click en el item: $newCity');
        },
        onDoubleTap:() {
          print('Doble click en el item: $newCity');
        },
        onLongPress: () {
          print('Click largo en el item: $newCity');
        },
      );
    }


  }