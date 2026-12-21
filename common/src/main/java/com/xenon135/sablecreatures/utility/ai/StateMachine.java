package com.xenon135.sablecreatures.utility.ai;

import java.util.ArrayList;
import java.util.function.BooleanSupplier;

public class StateMachine {

    private State currentState;

    public StateMachine(State initialState){
        currentState = initialState;
    }

    public void runStateMachine(){
        State newState = currentState.calculateNewState();
        if (newState != currentState){
            newState.reset();
            currentState = newState;
        }
        currentState.runAction();
    }

    public static abstract class State {
        final String name;
        final ArrayList<Transition> transitions;

        public State(String name){
            this.name = name;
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
        public abstract void reset();
        public abstract void runAction();
    }

    public static class SimpleState extends State{

        final Runnable action;

        public SimpleState(String name, Runnable action){
            super(name);
            this.action = action;
        }

        @Override
        public void reset() {}

        @Override
        public void runAction() {
            action.run();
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
