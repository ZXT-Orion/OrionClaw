/*
 * This file is auto-generated.  DO NOT MODIFY.
 */
package com.orion.orionclaw;
public interface IOrionClaw extends android.os.IInterface
{
  /** Default implementation for IOrionClaw. */
  public static class Default implements com.orion.orionclaw.IOrionClaw
  {
    /** Send a message and get a synchronous reply */
    @Override public java.lang.String sendMessage(java.lang.String message) throws android.os.RemoteException
    {
      return null;
    }
    /** Send a message asynchronously, receive replies via callback */
    @Override public void sendMessageAsync(java.lang.String message, com.orion.orionclaw.IOrionClawCallback callback) throws android.os.RemoteException
    {
    }
    /** Check if the service is ready to accept requests */
    @Override public boolean isReady() throws android.os.RemoteException
    {
      return false;
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements com.orion.orionclaw.IOrionClaw
  {
    /** Construct the stub at attach it to the interface. */
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an com.orion.orionclaw.IOrionClaw interface,
     * generating a proxy if needed.
     */
    public static com.orion.orionclaw.IOrionClaw asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof com.orion.orionclaw.IOrionClaw))) {
        return ((com.orion.orionclaw.IOrionClaw)iin);
      }
      return new com.orion.orionclaw.IOrionClaw.Stub.Proxy(obj);
    }
    @Override public android.os.IBinder asBinder()
    {
      return this;
    }
    @Override public boolean onTransact(int code, android.os.Parcel data, android.os.Parcel reply, int flags) throws android.os.RemoteException
    {
      java.lang.String descriptor = DESCRIPTOR;
      if (code >= android.os.IBinder.FIRST_CALL_TRANSACTION && code <= android.os.IBinder.LAST_CALL_TRANSACTION) {
        data.enforceInterface(descriptor);
      }
      switch (code)
      {
        case INTERFACE_TRANSACTION:
        {
          reply.writeString(descriptor);
          return true;
        }
      }
      switch (code)
      {
        case TRANSACTION_sendMessage:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _result = this.sendMessage(_arg0);
          reply.writeNoException();
          reply.writeString(_result);
          break;
        }
        case TRANSACTION_sendMessageAsync:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          com.orion.orionclaw.IOrionClawCallback _arg1;
          _arg1 = com.orion.orionclaw.IOrionClawCallback.Stub.asInterface(data.readStrongBinder());
          this.sendMessageAsync(_arg0, _arg1);
          reply.writeNoException();
          break;
        }
        case TRANSACTION_isReady:
        {
          boolean _result = this.isReady();
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        default:
        {
          return super.onTransact(code, data, reply, flags);
        }
      }
      return true;
    }
    private static class Proxy implements com.orion.orionclaw.IOrionClaw
    {
      private android.os.IBinder mRemote;
      Proxy(android.os.IBinder remote)
      {
        mRemote = remote;
      }
      @Override public android.os.IBinder asBinder()
      {
        return mRemote;
      }
      public java.lang.String getInterfaceDescriptor()
      {
        return DESCRIPTOR;
      }
      /** Send a message and get a synchronous reply */
      @Override public java.lang.String sendMessage(java.lang.String message) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.lang.String _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(message);
          boolean _status = mRemote.transact(Stub.TRANSACTION_sendMessage, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readString();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Send a message asynchronously, receive replies via callback */
      @Override public void sendMessageAsync(java.lang.String message, com.orion.orionclaw.IOrionClawCallback callback) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(message);
          _data.writeStrongInterface(callback);
          boolean _status = mRemote.transact(Stub.TRANSACTION_sendMessageAsync, _data, _reply, 0);
          _reply.readException();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
      }
      /** Check if the service is ready to accept requests */
      @Override public boolean isReady() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_isReady, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
    }
    static final int TRANSACTION_sendMessage = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_sendMessageAsync = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_isReady = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
  }
  public static final java.lang.String DESCRIPTOR = "com.orion.orionclaw.IOrionClaw";
  /** Send a message and get a synchronous reply */
  public java.lang.String sendMessage(java.lang.String message) throws android.os.RemoteException;
  /** Send a message asynchronously, receive replies via callback */
  public void sendMessageAsync(java.lang.String message, com.orion.orionclaw.IOrionClawCallback callback) throws android.os.RemoteException;
  /** Check if the service is ready to accept requests */
  public boolean isReady() throws android.os.RemoteException;
}
