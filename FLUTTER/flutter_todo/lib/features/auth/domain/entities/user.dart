import 'package:equatable/equatable.dart';

class User extends Equatable {
  final int? id;
  //final String name;
  final Object _transientIdenty = Object(); 
  final String email;

  User({this.id, required this.email,
    //required this.email,
  }){
    if(id != null && id! <= 0){
      throw ArgumentError.value(id, "id", "Debe ser positivo");
    }
    if(email.trim().isEmpty){
      throw ArgumentError.value(email, "email", "No puede estar vacio");
    }
  }

  /*@override
  List<Object?> get props { 
  if(id != null){
    return [id];
  }
  return [_transientIdenty];
  }
  ??: Significa que se utiliza el valor de la izquierda si es distinto de 1
  Si es null se utiliza el de la derecha, en este caso _transientIdenty
  */
 //es lo mismo que el de arriba
    @override
  List<Object?> get props { 
  return [id ?? _transientIdenty];
  }
}