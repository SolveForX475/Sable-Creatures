package com.xenon135.sablecreatures.utility.ai;

import java.util.ArrayList;
import java.util.function.BooleanSupplier;

public class StateMachine {

    private State currentState;

    public void runStateMachine(){
        currentState = currentState.calculateNewState();
        currentState.action.run();
    }

    public static class State {
        final String name;
        final Runnable action;
        final ArrayList<Transition> transitions;

        public State(String name, Runnable action){
            this.name = name;
            this.action = action;
            transitions = new ArrayList<Transition>();
        }

        public void addTransition(Transition newTransition){
            transitions.add(newTransition);
        }

        public State calculateNewState(){
            for (Transition transition : transitions){
                if (transition.condition.getAsBoolean()){
                    return transition.newState;
                }
            }
            return this;
        }
    }

    public static class Transition{
        final BooleanSupplier condition;
        final State newState;

        public Transition(BooleanSupplier condition, State newState){
            this.condition = condition;
            this.newState = newState;
        }
    }
}
