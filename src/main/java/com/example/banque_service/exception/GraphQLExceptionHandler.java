package com.example.banque_service.exception;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

@Component
public class GraphQLExceptionHandler extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        String message = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
        ErrorType errorType = ErrorType.INTERNAL_ERROR;

        if (ex instanceof IllegalArgumentException) {
            errorType = ErrorType.BAD_REQUEST;
        } else if (message.toLowerCase().contains("not found")) {
            errorType = ErrorType.NOT_FOUND;
        }

        return GraphqlErrorBuilder.newError(env)
                .errorType(errorType)
                .message("%s", message)
                .build();
    }
}
