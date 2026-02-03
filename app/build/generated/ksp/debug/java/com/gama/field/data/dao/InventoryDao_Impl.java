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
import com.gama.field.data.model.InventoryItem;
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
public final class InventoryDao_Impl implements InventoryDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<InventoryItem> __insertionAdapterOfInventoryItem;

  private final EntityDeletionOrUpdateAdapter<InventoryItem> __deletionAdapterOfInventoryItem;

  private final EntityDeletionOrUpdateAdapter<InventoryItem> __updateAdapterOfInventoryItem;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public InventoryDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfInventoryItem = new EntityInsertionAdapter<InventoryItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `inventory` (`id`,`fecha`,`nodo`,`contrato`,`municipio`,`sector`,`subestacion`,`codigoLinea`,`item`,`estructura`,`descripcion`,`latitud`,`longitud`,`material`,`observaciones`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final InventoryItem entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getFecha());
        statement.bindString(3, entity.getNodo());
        statement.bindString(4, entity.getContrato());
        statement.bindString(5, entity.getMunicipio());
        statement.bindString(6, entity.getSector());
        statement.bindString(7, entity.getSubestacion());
        statement.bindString(8, entity.getCodigoLinea());
        statement.bindString(9, entity.getItem());
        statement.bindString(10, entity.getEstructura());
        statement.bindString(11, entity.getDescripcion());
        statement.bindString(12, entity.getLatitud());
        statement.bindString(13, entity.getLongitud());
        statement.bindString(14, entity.getMaterial());
        statement.bindString(15, entity.getObservaciones());
        statement.bindLong(16, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfInventoryItem = new EntityDeletionOrUpdateAdapter<InventoryItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `inventory` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final InventoryItem entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfInventoryItem = new EntityDeletionOrUpdateAdapter<InventoryItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `inventory` SET `id` = ?,`fecha` = ?,`nodo` = ?,`contrato` = ?,`municipio` = ?,`sector` = ?,`subestacion` = ?,`codigoLinea` = ?,`item` = ?,`estructura` = ?,`descripcion` = ?,`latitud` = ?,`longitud` = ?,`material` = ?,`observaciones` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final InventoryItem entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getFecha());
        statement.bindString(3, entity.getNodo());
        statement.bindString(4, entity.getContrato());
        statement.bindString(5, entity.getMunicipio());
        statement.bindString(6, entity.getSector());
        statement.bindString(7, entity.getSubestacion());
        statement.bindString(8, entity.getCodigoLinea());
        statement.bindString(9, entity.getItem());
        statement.bindString(10, entity.getEstructura());
        statement.bindString(11, entity.getDescripcion());
        statement.bindString(12, entity.getLatitud());
        statement.bindString(13, entity.getLongitud());
        statement.bindString(14, entity.getMaterial());
        statement.bindString(15, entity.getObservaciones());
        statement.bindLong(16, entity.getCreatedAt());
        statement.bindLong(17, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM inventory";
        return _query;
      }
    };
  }

  @Override
  public Object insertInventory(final InventoryItem item,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfInventoryItem.insertAndReturnId(item);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteInventory(final InventoryItem item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfInventoryItem.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateInventory(final InventoryItem item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfInventoryItem.handle(item);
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
  public Flow<List<InventoryItem>> getAllInventory() {
    final String _sql = "SELECT * FROM inventory ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"inventory"}, new Callable<List<InventoryItem>>() {
      @Override
      @NonNull
      public List<InventoryItem> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfNodo = CursorUtil.getColumnIndexOrThrow(_cursor, "nodo");
          final int _cursorIndexOfContrato = CursorUtil.getColumnIndexOrThrow(_cursor, "contrato");
          final int _cursorIndexOfMunicipio = CursorUtil.getColumnIndexOrThrow(_cursor, "municipio");
          final int _cursorIndexOfSector = CursorUtil.getColumnIndexOrThrow(_cursor, "sector");
          final int _cursorIndexOfSubestacion = CursorUtil.getColumnIndexOrThrow(_cursor, "subestacion");
          final int _cursorIndexOfCodigoLinea = CursorUtil.getColumnIndexOrThrow(_cursor, "codigoLinea");
          final int _cursorIndexOfItem = CursorUtil.getColumnIndexOrThrow(_cursor, "item");
          final int _cursorIndexOfEstructura = CursorUtil.getColumnIndexOrThrow(_cursor, "estructura");
          final int _cursorIndexOfDescripcion = CursorUtil.getColumnIndexOrThrow(_cursor, "descripcion");
          final int _cursorIndexOfLatitud = CursorUtil.getColumnIndexOrThrow(_cursor, "latitud");
          final int _cursorIndexOfLongitud = CursorUtil.getColumnIndexOrThrow(_cursor, "longitud");
          final int _cursorIndexOfMaterial = CursorUtil.getColumnIndexOrThrow(_cursor, "material");
          final int _cursorIndexOfObservaciones = CursorUtil.getColumnIndexOrThrow(_cursor, "observaciones");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<InventoryItem> _result = new ArrayList<InventoryItem>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final InventoryItem _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpFecha;
            _tmpFecha = _cursor.getString(_cursorIndexOfFecha);
            final String _tmpNodo;
            _tmpNodo = _cursor.getString(_cursorIndexOfNodo);
            final String _tmpContrato;
            _tmpContrato = _cursor.getString(_cursorIndexOfContrato);
            final String _tmpMunicipio;
            _tmpMunicipio = _cursor.getString(_cursorIndexOfMunicipio);
            final String _tmpSector;
            _tmpSector = _cursor.getString(_cursorIndexOfSector);
            final String _tmpSubestacion;
            _tmpSubestacion = _cursor.getString(_cursorIndexOfSubestacion);
            final String _tmpCodigoLinea;
            _tmpCodigoLinea = _cursor.getString(_cursorIndexOfCodigoLinea);
            final String _tmpItem;
            _tmpItem = _cursor.getString(_cursorIndexOfItem);
            final String _tmpEstructura;
            _tmpEstructura = _cursor.getString(_cursorIndexOfEstructura);
            final String _tmpDescripcion;
            _tmpDescripcion = _cursor.getString(_cursorIndexOfDescripcion);
            final String _tmpLatitud;
            _tmpLatitud = _cursor.getString(_cursorIndexOfLatitud);
            final String _tmpLongitud;
            _tmpLongitud = _cursor.getString(_cursorIndexOfLongitud);
            final String _tmpMaterial;
            _tmpMaterial = _cursor.getString(_cursorIndexOfMaterial);
            final String _tmpObservaciones;
            _tmpObservaciones = _cursor.getString(_cursorIndexOfObservaciones);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new InventoryItem(_tmpId,_tmpFecha,_tmpNodo,_tmpContrato,_tmpMunicipio,_tmpSector,_tmpSubestacion,_tmpCodigoLinea,_tmpItem,_tmpEstructura,_tmpDescripcion,_tmpLatitud,_tmpLongitud,_tmpMaterial,_tmpObservaciones,_tmpCreatedAt);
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
  public Object getInventoryById(final long id,
      final Continuation<? super InventoryItem> $completion) {
    final String _sql = "SELECT * FROM inventory WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<InventoryItem>() {
      @Override
      @Nullable
      public InventoryItem call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfNodo = CursorUtil.getColumnIndexOrThrow(_cursor, "nodo");
          final int _cursorIndexOfContrato = CursorUtil.getColumnIndexOrThrow(_cursor, "contrato");
          final int _cursorIndexOfMunicipio = CursorUtil.getColumnIndexOrThrow(_cursor, "municipio");
          final int _cursorIndexOfSector = CursorUtil.getColumnIndexOrThrow(_cursor, "sector");
          final int _cursorIndexOfSubestacion = CursorUtil.getColumnIndexOrThrow(_cursor, "subestacion");
          final int _cursorIndexOfCodigoLinea = CursorUtil.getColumnIndexOrThrow(_cursor, "codigoLinea");
          final int _cursorIndexOfItem = CursorUtil.getColumnIndexOrThrow(_cursor, "item");
          final int _cursorIndexOfEstructura = CursorUtil.getColumnIndexOrThrow(_cursor, "estructura");
          final int _cursorIndexOfDescripcion = CursorUtil.getColumnIndexOrThrow(_cursor, "descripcion");
          final int _cursorIndexOfLatitud = CursorUtil.getColumnIndexOrThrow(_cursor, "latitud");
          final int _cursorIndexOfLongitud = CursorUtil.getColumnIndexOrThrow(_cursor, "longitud");
          final int _cursorIndexOfMaterial = CursorUtil.getColumnIndexOrThrow(_cursor, "material");
          final int _cursorIndexOfObservaciones = CursorUtil.getColumnIndexOrThrow(_cursor, "observaciones");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final InventoryItem _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpFecha;
            _tmpFecha = _cursor.getString(_cursorIndexOfFecha);
            final String _tmpNodo;
            _tmpNodo = _cursor.getString(_cursorIndexOfNodo);
            final String _tmpContrato;
            _tmpContrato = _cursor.getString(_cursorIndexOfContrato);
            final String _tmpMunicipio;
            _tmpMunicipio = _cursor.getString(_cursorIndexOfMunicipio);
            final String _tmpSector;
            _tmpSector = _cursor.getString(_cursorIndexOfSector);
            final String _tmpSubestacion;
            _tmpSubestacion = _cursor.getString(_cursorIndexOfSubestacion);
            final String _tmpCodigoLinea;
            _tmpCodigoLinea = _cursor.getString(_cursorIndexOfCodigoLinea);
            final String _tmpItem;
            _tmpItem = _cursor.getString(_cursorIndexOfItem);
            final String _tmpEstructura;
            _tmpEstructura = _cursor.getString(_cursorIndexOfEstructura);
            final String _tmpDescripcion;
            _tmpDescripcion = _cursor.getString(_cursorIndexOfDescripcion);
            final String _tmpLatitud;
            _tmpLatitud = _cursor.getString(_cursorIndexOfLatitud);
            final String _tmpLongitud;
            _tmpLongitud = _cursor.getString(_cursorIndexOfLongitud);
            final String _tmpMaterial;
            _tmpMaterial = _cursor.getString(_cursorIndexOfMaterial);
            final String _tmpObservaciones;
            _tmpObservaciones = _cursor.getString(_cursorIndexOfObservaciones);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new InventoryItem(_tmpId,_tmpFecha,_tmpNodo,_tmpContrato,_tmpMunicipio,_tmpSector,_tmpSubestacion,_tmpCodigoLinea,_tmpItem,_tmpEstructura,_tmpDescripcion,_tmpLatitud,_tmpLongitud,_tmpMaterial,_tmpObservaciones,_tmpCreatedAt);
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
