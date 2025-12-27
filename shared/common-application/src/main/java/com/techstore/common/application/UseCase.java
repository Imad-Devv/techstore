package com.techstore.common.application;

/**
 * Marker interface for all use cases in the application layer.
 * Use cases orchestrate the flow of data and business logic.
 *
 * @param <I> Input type (Command/Query)
 * @param <O> Output type (DTO/Result)
 */
public interface UseCase<I, O> {

    /**
     * Executes the use case with the given input
     * @param input the use case input
     * @return the use case output
     */
    O execute(I input);
}