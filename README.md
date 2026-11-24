<div align="center">

# Mawlana Bhashani Science and Technology University

### Department of Information and Communication Technology

**3rd year 1st semester B.Sc. (Engg) Final Examination-2026**

**Course Title:** Software Engineering and Project Management  
**Course Code:** ICT-3107

**Time:** 1 Hour &nbsp;&nbsp;|&nbsp;&nbsp; **Total Marks:** 40

*Answer all the questions. The figures in the right margin indicate full marks.*

</div>

---

## 1.

**(a)** Define software design. Name the two basic steps of the software design process. **[2]**

**(b)** Explain how *modularity and decomposition*, *abstraction*, and *information hiding* help to produce a good software design. Describe low coupling and high cohesion as the criteria for a good split. **[4]**

**(c)** A library system has all its user interface code, business rules, and database access code written inside one large class. Analyze the problems of this design in terms of coupling and cohesion. Propose a better decomposition for it. **[4]**

---

## 2.

Consider the following Java class:

```java
class Thermostat {
    private double temp;
    private boolean heating;
    private Heater h;

    public Thermostat(Heater ah) {
        h = ah;
        heating = false;
    }
    public void setTemp(double t) {
        temp = t;
    }
    public void check() {
        if (temp < 18) {
            h.on();
            heating = true;
        } else if (temp > 24) {
            h.off();
            heating = false;
        }
    }
    public void reset() {
        heating = false;
    }
}
```

**(a)** Define Coupling Between Object classes (CBO) and Weighted Methods per Class (WMC). **[2]**

**(b)** Calculate CBO, LCOM2, WMC (McCabe version), and RFC for the `Thermostat` class. Show your calculations. **[4]**

**(c)** Evaluate the cohesion and complexity of the `Thermostat` class using your results. Explain what an LCOM3 value greater than 1 indicates, and why. Suggest two changes that could improve the design. **[4]**

---

## 3.

**(a)** Define software architecture. List any two architectural styles. **[2]**

**(b)** An online shop supports payment by credit card, mobile banking, and cash on delivery. The `Checkout` class currently uses a long if-else chain to choose the payment algorithm. Apply the **Strategy** pattern to this problem. Draw the class diagram, identify the participants, and state two benefits of your solution. **[4]**

**(c)** A text editor's `TextView` must support optional borders, scroll bars, and shadows, in any combination, and these must be added or removed at runtime. Analyze why subclassing is impractical here. Then design a solution using the **Decorator** pattern and show its structure. **[4]**

---

## 4.

**(a)** Explain the role of the **Data Mapper** pattern. Why does it fit well with the Domain Model pattern? **[2]**

**(b)** A `Vehicle` class has two subclasses, `Car` (with attribute `doors`) and `Truck` (with attribute `loadCapacity`). Apply the three inheritance mapping patterns (Single Table, Class Table, and Concrete Table Inheritance) to show the database tables for each. Write one disadvantage of each pattern. **[4]**

**(c)** A hospital registration form has inconsistent button placement, uses red and green alone to show patient status, and gives no way to undo a wrong entry. Evaluate this interface against the UI design principles (consistency, recoverability, user diversity, and color usage). Propose an improved design. **[4]**
