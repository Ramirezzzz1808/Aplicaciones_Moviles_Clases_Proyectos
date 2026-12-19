import 'package:flutter/material.dart';
import 'city.dart';
import 'dart:developer' as developer;

class MyAppSecond extends StatefulWidget {
  const MyAppSecond({super.key});

  @override
  State<MyAppSecond> createState() {
    return _MyAppSecondState();
  }
}

class _MyAppSecondState extends State<MyAppSecond> {
  final List<String> cities = [
    'Ambato',
    'Guayaquil',
    'Quito',
    'Cuenca',
    'Loja',
    'Machala',
    'Manta'
  ];

  // Widget reutilizable para no repetir la lista
  Widget _buildCityList() {
    return Container(
      height: 250,
      width: 250,
      child: ListView.builder(
        scrollDirection: Axis.vertical,
        itemCount: cities.length,
        itemBuilder: (context, position) {
          // ✅ Se usa position, no cities.toString()
          return City(newCity: cities[position]);
        },
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      theme: ThemeData(useMaterial3: false),
      title: 'Aplicacion utilizando StatelessWidget',
      home: Scaffold(
        appBar: AppBar(title: const Text("Titulo del AppBar")),

        // Stack permite superponer widgets y alinearlos en las esquinas
        body: Stack(
          children: [
            // Lista en la esquina superior izquierda
            Align(
              alignment: Alignment.topLeft,
              child: _buildCityList(),
            ),
            // Lista duplicada en la esquina inferior derecha
            Align(
              alignment: Alignment.bottomRight,
              child: _buildCityList(),
            ),
          ],
        ),

        floatingActionButton: FloatingActionButton(
          onPressed: () {
            setState(() {});
            print('Numero de items: ${cities.length}');
            developer.log('Click en el boton', name: 'MyApp');
            cities.add('Nueva ciudad');
          },
          child: Icon(Icons.add),
        ),
      ),
    );
  }
}