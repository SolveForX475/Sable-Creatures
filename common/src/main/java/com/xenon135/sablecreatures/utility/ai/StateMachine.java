package com.xenon135.sablecreatures.utility.ai;

import java.util.ArrayList;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public class StateMachine {

    private final ArrayList<Transition> transitions = new ArrayList<Transition>();
    private String currentState;
    private String defaultState;

    public void addTransition(Transition transition){
        transitions.add(transition);
    }

    public void setDefaultState(String newDefaultState){
        this.defaultState = newDefaultState;
    }

    public void execute(){
        if (currentState == null){
            currentState = defaultState;
        }
        for (Transition transition : transitions) {
            if (Objects.equals(transition.fromState, currentState) && transition.condition.getAsBoolean()){
                currentState = transition.toState;
                break;
            }
        }
    }

    public String getCurrentState(){
        return currentState;
    }

    public static class Transition {
        String fromState;
        String toState;
        BooleanSupplier condition;

        public Transition(String fromState, String toState, BooleanSupplier condition){
            this.fromState = fromState;
            this.toState = toState;
            this.condition = condition;
        }
    }
}
