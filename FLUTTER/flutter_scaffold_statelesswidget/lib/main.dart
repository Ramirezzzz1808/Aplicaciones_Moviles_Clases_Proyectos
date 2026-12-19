
import 'package:flutter/material.dart';
import 'city.dart';
import 'dart:developer' as developer; //para usar el log
import 'package:flutter_scaffold_statelesswidget/myapp_second.dart';

void main() {
  runApp(MyAppSecond());
}

class MyApp extends StatefulWidget {
  const MyApp({super.key});
  @override
  State<MyApp> createState() => _MyAppState();
}

class _MyAppState extends State<MyApp> {
  final List<String> cities = [
    'Ambato', 'Guayaquil', 'Quito', 'Cuenca', 'Loja', 'Machala', 'Manta'
  ];

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      theme: ThemeData(useMaterial3: false),
      title: 'Aplicacion utilizando StatelessWidget',
      home: Scaffold(
        appBar: AppBar(title: const Text("Titulo del AppBar")),
        body: ListView(
          children: cities.map((item) => City(newCity: item)).toList(),
        ),
        floatingActionButton: FloatingActionButton(
          onPressed: () {
            setState(() {
              cities.add('Nueva ciudad');
            });
            print('Numero de items: ${cities.length}');
            developer.log('Click en el boton', name: 'MyApp');
          },
          child: const Icon(Icons.add),
        ),
      ),
    );
  }
}

