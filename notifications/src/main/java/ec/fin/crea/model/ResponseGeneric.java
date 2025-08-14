package ec.fin.crea.model;


    public class ResponseGeneric<T> {

        private boolean success;
        private String message;
        private T data;
        private String id;

        public ResponseGeneric(boolean success, String message, T data,String id) {
            this.success = success;
            this.message = message;
            this.data = data;
            this.id = id;
        }


        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public T getData() {
            return data;
        }

        public void setData(T data) {
            this.data = data;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

    }


