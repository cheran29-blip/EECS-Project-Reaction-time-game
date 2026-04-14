const int LED = 4;
const int BUTTON = 6;
const int BUZZER = 5;

unsigned long startTime;
unsigned long reactionTime;

void setup() {
  pinMode(LED, OUTPUT);
  pinMode(BUTTON, INPUT);
  pinMode(BUZZER, OUTPUT);

  Serial.begin(9600);
  randomSeed(analogRead(0));
}

void loop() {
  Serial.println("WAIT");

  int waitTime = random(2000, 5000);
  unsigned long waitStart = millis();

  // false start check during waiting period
  while (millis() - waitStart < waitTime) {
    if (digitalRead(BUTTON) == HIGH) {
      Serial.println("FALSE_START");
      tone(BUZZER, 200, 300);
      delay(2000);
      return;
    }
  }

  digitalWrite(LED, HIGH);
  tone(BUZZER, 1000, 100);
  Serial.println("LIGHT_ON");

  startTime = millis();

  while (digitalRead(BUTTON) == LOW) {
    delay(5);
  }

  reactionTime = millis() - startTime;

  Serial.print("TIME:");
  Serial.println(reactionTime);

  digitalWrite(LED, LOW);
  Serial.println("LIGHT_OFF");

  delay(2000);
}
