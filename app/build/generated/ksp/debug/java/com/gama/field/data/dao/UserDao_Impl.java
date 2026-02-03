package com.gama.field.data.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.gama.field.data.model.Converters;
import com.gama.field.data.model.User;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class UserDao_Impl implements UserDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<User> __insertionAdapterOfUser;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<User> __deletionAdapterOfUser;

  private final EntityDeletionOrUpdateAdapter<User> __updateAdapterOfUser;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public UserDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfUser = new EntityInsertionAdapter<User>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `users` (`id`,`codigoUsuario`,`direccion`,`contador`,`marca`,`acometida`,`fases`,`carga`,`tipoServicio`,`observaciones`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final User entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getCodigoUsuario());
        statement.bindString(3, entity.getDireccion());
        statement.bindString(4, entity.getContador());
        statement.bindString(5, entity.getMarca());
        statement.bindString(6, entity.getAcometida());
        final String _tmp = __converters.fromStringList(entity.getFases());
        statement.bindString(7, _tmp);
        statement.bindString(8, entity.getCarga());
        statement.bindString(9, entity.getTipoServicio());
        statement.bindString(10, entity.getObservaciones());
        statement.bindLong(11, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfUser = new EntityDeletionOrUpdateAdapter<User>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `users` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final User entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfUser = new EntityDeletionOrUpdateAdapter<User>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `users` SET `id` = ?,`codigoUsuario` = ?,`direccion` = ?,`contador` = ?,`marca` = ?,`acometida` = ?,`fases` = ?,`carga` = ?,`tipoServicio` = ?,`observaciones` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final User entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getCodigoUsuario());
        statement.bindString(3, entity.getDireccion());
        statement.bindString(4, entity.getContador());
        statement.bindString(5, entity.getMarca());
        statement.bindString(6, entity.getAcometida());
        final String _tmp = __converters.fromStringList(entity.getFases());
        statement.bindString(7, _tmp);
        statement.bindString(8, entity.getCarga());
        statement.bindString(9, entity.getTipoServicio());
        statement.bindString(10, entity.getObservaciones());
        statement.bindLong(11, entity.getCreatedAt());
        statement.bindLong(12, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM users";
        return _query;
      }
    };
  }

  @Override
  public Object insertUser(final User user, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfUser.insertAndReturnId(user);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteUser(final User user, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfUser.handle(user);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateUser(final User user, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfUser.handle(user);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<User>> getAllUsers() {
    final String _sql = "SELECT * FROM users ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"users"}, new Callable<List<User>>() {
      @Override
      @NonNull
      public List<User> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCodigoUsuario = CursorUtil.getColumnIndexOrThrow(_cursor, "codigoUsuario");
          final int _cursorIndexOfDireccion = CursorUtil.getColumnIndexOrThrow(_cursor, "direccion");
          final int _cursorIndexOfContador = CursorUtil.getColumnIndexOrThrow(_cursor, "contador");
          final int _cursorIndexOfMarca = CursorUtil.getColumnIndexOrThrow(_cursor, "marca");
          final int _cursorIndexOfAcometida = CursorUtil.getColumnIndexOrThrow(_cursor, "acometida");
          final int _cursorIndexOfFases = CursorUtil.getColumnIndexOrThrow(_cursor, "fases");
          final int _cursorIndexOfCarga = CursorUtil.getColumnIndexOrThrow(_cursor, "carga");
          final int _cursorIndexOfTipoServicio = CursorUtil.getColumnIndexOrThrow(_cursor, "tipoServicio");
          final int _cursorIndexOfObservaciones = CursorUtil.getColumnIndexOrThrow(_cursor, "observaciones");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<User> _result = new ArrayList<User>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final User _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCodigoUsuario;
            _tmpCodigoUsuario = _cursor.getString(_cursorIndexOfCodigoUsuario);
            final String _tmpDireccion;
            _tmpDireccion = _cursor.getString(_cursorIndexOfDireccion);
            final String _tmpContador;
            _tmpContador = _cursor.getString(_cursorIndexOfContador);
            final String _tmpMarca;
            _tmpMarca = _cursor.getString(_cursorIndexOfMarca);
            final String _tmpAcometida;
            _tmpAcometida = _cursor.getString(_cursorIndexOfAcometida);
            final List<String> _tmpFases;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfFases);
            _tmpFases = __converters.toStringList(_tmp);
            final String _tmpCarga;
            _tmpCarga = _cursor.getString(_cursorIndexOfCarga);
            final String _tmpTipoServicio;
            _tmpTipoServicio = _cursor.getString(_cursorIndexOfTipoServicio);
            final String _tmpObservaciones;
            _tmpObservaciones = _cursor.getString(_cursorIndexOfObservaciones);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new User(_tmpId,_tmpCodigoUsuario,_tmpDireccion,_tmpContador,_tmpMarca,_tmpAcometida,_tmpFases,_tmpCarga,_tmpTipoServicio,_tmpObservaciones,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getUserById(final long id, final Continuation<? super User> $completion) {
    final String _sql = "SELECT * FROM users WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<User>() {
      @Override
      @Nullable
      public User call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCodigoUsuario = CursorUtil.getColumnIndexOrThrow(_cursor, "codigoUsuario");
          final int _cursorIndexOfDireccion = CursorUtil.getColumnIndexOrThrow(_cursor, "direccion");
          final int _cursorIndexOfContador = CursorUtil.getColumnIndexOrThrow(_cursor, "contador");
          final int _cursorIndexOfMarca = CursorUtil.getColumnIndexOrThrow(_cursor, "marca");
          final int _cursorIndexOfAcometida = CursorUtil.getColumnIndexOrThrow(_cursor, "acometida");
          final int _cursorIndexOfFases = CursorUtil.getColumnIndexOrThrow(_cursor, "fases");
          final int _cursorIndexOfCarga = CursorUtil.getColumnIndexOrThrow(_cursor, "carga");
          final int _cursorIndexOfTipoServicio = CursorUtil.getColumnIndexOrThrow(_cursor, "tipoServicio");
          final int _cursorIndexOfObservaciones = CursorUtil.getColumnIndexOrThrow(_cursor, "observaciones");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final User _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCodigoUsuario;
            _tmpCodigoUsuario = _cursor.getString(_cursorIndexOfCodigoUsuario);
            final String _tmpDireccion;
            _tmpDireccion = _cursor.getString(_cursorIndexOfDireccion);
            final String _tmpContador;
            _tmpContador = _cursor.getString(_cursorIndexOfContador);
            final String _tmpMarca;
            _tmpMarca = _cursor.getString(_cursorIndexOfMarca);
            final String _tmpAcometida;
            _tmpAcometida = _cursor.getString(_cursorIndexOfAcometida);
            final List<String> _tmpFases;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfFases);
            _tmpFases = __converters.toStringList(_tmp);
            final String _tmpCarga;
            _tmpCarga = _cursor.getString(_cursorIndexOfCarga);
            final String _tmpTipoServicio;
            _tmpTipoServicio = _cursor.getString(_cursorIndexOfTipoServicio);
            final String _tmpObservaciones;
            _tmpObservaciones = _cursor.getString(_cursorIndexOfObservaciones);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new User(_tmpId,_tmpCodigoUsuario,_tmpDireccion,_tmpContador,_tmpMarca,_tmpAcometida,_tmpFases,_tmpCarga,_tmpTipoServicio,_tmpObservaciones,_tmpCreatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
