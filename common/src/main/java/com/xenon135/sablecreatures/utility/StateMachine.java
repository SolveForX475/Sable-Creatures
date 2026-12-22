package com.xenon135.sablecreatures.utility;

import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.function.TriConsumer;

import java.util.ArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class StateMachine {

    private State currentState;

    public StateMachine(State initialState){
        currentState = initialState;
    }

    public void runStatePhysAction(ServerSubLevel subLevel, RigidBodyHandle handle, double timeStep){
        currentState.runPhysAction(subLevel, handle, timeStep);
    }

    public void updateState(){
        State newState = currentState.calculateNewState();
        if (newState != currentState){
            newState.reset();
            currentState = newState;
        }
    }

    public void runStateTickAction(Level level){
        currentState.runTickAction(level);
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
        public abstract void runPhysAction(ServerSubLevel subLevel, RigidBodyHandle handle, double timeStep);
        public abstract void runTickAction(Level level);
    }

    public static class SimpleState extends State{

        final TriConsumer<ServerSubLevel, RigidBodyHandle, Double> physAction;
        final Consumer<Level> tickAction;

        public SimpleState(String name, TriConsumer<ServerSubLevel, RigidBodyHandle, Double> physAction, Consumer<Level> tickAction){
            super(name);
            this.physAction = physAction;
            this.tickAction = tickAction;
        }

        @Override
        public void reset() {}

        @Override
        public void runPhysAction(ServerSubLevel subLevel, RigidBodyHandle handle, double timeStep) {
            physAction.accept(subLevel, handle, timeStep);
        }

        @Override
        public void runTickAction(Level level) {
            tickAction.accept(level);
        }
    }

    public static class TimedState extends SimpleState{
        private int ticks = 0;
        public TimedState(String name, TriConsumer<ServerSubLevel, RigidBodyHandle, Double> physAction, Consumer<Level> tickAction) {
            super(name, physAction, tickAction);
        }

        @Override
        public void runTickAction(Level level) {
            ticks++;
            super.runTickAction(level);
        }

        @Override
        public void reset() {
            ticks = 0;
        }

        public int getTicks(){
            return ticks;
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
