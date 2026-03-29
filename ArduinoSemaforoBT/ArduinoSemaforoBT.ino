int gPin = 7;
int yPin = 8;
int rPin = 9;
 
void setup() {
  Serial.begin(9600);
  pinMode(gPin, OUTPUT);
  pinMode(yPin, OUTPUT);
  pinMode(rPin, OUTPUT);
  Serial.println("Conectado");
}
 
void loop() {
  if (Serial.available()) {
    char dato = Serial.read();
 
    switch(dato){
      case '0':
        digitalWrite(gPin, LOW);
        digitalWrite(yPin, LOW);
        digitalWrite(rPin, LOW);
        Serial.println("Todo Apagado");
        break;
      case '1':
        digitalWrite(gPin, HIGH);
        Serial.println("Verde Encendido");
        break;
      case '2':
        digitalWrite(gPin, LOW);
        Serial.println("Verde Apagado");
        break;
      case '3':
        digitalWrite(yPin, HIGH);
        Serial.println("Amarillo Encendido");
        break;
      case '4':
        digitalWrite(yPin, LOW);
        Serial.println("Amarillo Apagado");
        break;
      case '5':
        digitalWrite(rPin, HIGH);
        Serial.println("Rojo Encendido");
        break;
      case '6':
        digitalWrite(rPin, LOW);
        Serial.println("Rojo Apagado");
        break;
    }
  }
}