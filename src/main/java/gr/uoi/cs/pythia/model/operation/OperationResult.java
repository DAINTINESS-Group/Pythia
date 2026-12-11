package gr.uoi.cs.pythia.model.operation;

//Generic container for the result of a profiling operation
public class OperationResult<E> {

    private final OperationType operationType;  //type of profiling operation performed
    private final boolean success;              //whether the operation completed successfully
    private final String errorCode;             //error code in case of failure
    private final E result;                     //analytical result of the operation

    public OperationResult(OperationType operationType, boolean success, String errorCode, E result) {
        this.operationType = operationType;
        this.success = success;
        this.errorCode = errorCode;
        this.result = result;
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public E getResult() {
        return result;
    }
}
