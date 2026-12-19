import 'package:flutter/material.dart';

class CounterScreen extends StatefulWidget {
  const CounterScreen({super.key});

  @override
  State<CounterScreen> createState() => _CounterScreenState();
}

class _CounterScreenState extends State<CounterScreen> {
  int _counter = 0;
  void _increase() {
    setState(() {});
      _counter++;
  }

  void _rese() {
    setState(() {});
      _counter=0;
  }

  void _decrease(){
    setState(() {});
      if(_counter>0){
      _counter--;
      }
  }

  @override
  Widget build(BuildContext context){
    return Scaffold(
      appBar: AppBar(title: Text('Contador con StatefullWidget-setState'),), 
      body: Center(child: Column(
      mainAxisAlignment: MainAxisAlignment.center,
      children:[
        Text('Ha presionado el boton:', style: TextStyle(fontSize: 25),),
        //SizedBox(height:70,),
        Spacer(flex:2,),
        Text('$_counter', style: TextStyle(fontSize: 70,fontWeight: FontWeight.bold)),

        Spacer(),
        ElevatedButton(
          onPressed:(){
              _increase();
          } , 
        child: Text('Incrementar'),
        ),

        Spacer(flex:2,),

        ElevatedButton(
          onPressed:(){
            /*setState((){});
            _counter=0;*/
            _rese();
        },
          child:Text('Resetear'),
          ),

        Spacer(),
        ElevatedButton(
          onPressed:(){
            /*setState((){});
            _counter--;*/
            _decrease();
        },
          child:Text('Decrementar'),
          ),
      ],
      ),
      ),
    );
  }
}