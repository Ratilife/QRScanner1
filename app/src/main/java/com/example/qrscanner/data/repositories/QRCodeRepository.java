package com.example.qrscanner.data.repositories;

import android.app.Application;
import android.os.AsyncTask;

import androidx.lifecycle.LiveData;

import com.example.qrscanner.data.local.QRCodeDatabase;
import com.example.qrscanner.data.local.QRCodeDao;
import com.example.qrscanner.data.local.entities.QRCodeEntity;
import com.example.qrscanner.models.QRCode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class QRCodeRepository {
    private QRCodeDao qrCodeDao;
    private LiveData<List<QRCodeEntity>> allCodes;
    private List<QRCode> sessionCodes = new ArrayList<>();

    public QRCodeRepository(Application application) {
        QRCodeDatabase database = QRCodeDatabase.getInstance(application);
        qrCodeDao = database.qrCodeDao();
        allCodes = qrCodeDao.getAllCodes();
    }

    public LiveData<List<QRCodeEntity>> getAllCodes() {
        return allCodes;
    }

    public void insert(QRCode qrCode) {
        QRCodeEntity entity = new QRCodeEntity(qrCode.getValue(), qrCode.getScanDate());
        new InsertQRCodeAsyncTask(qrCodeDao).execute(entity);
    }

    // Session management
    public void addSessionCode(QRCode qrCode) {
        sessionCodes.add(qrCode);
    }

    public List<QRCode> getSessionCodes() {
        return sessionCodes;
    }

    private static class InsertQRCodeAsyncTask extends AsyncTask<QRCodeEntity, Void, Void> {
        private QRCodeDao qrCodeDao;

        private InsertQRCodeAsyncTask(QRCodeDao qrCodeDao) {
            this.qrCodeDao = qrCodeDao;
        }

        @Override
        protected Void doInBackground(QRCodeEntity... qrCodeEntities) {
            qrCodeDao.insert(qrCodeEntities[0]);
            return null;
        }
    }


    /**
     * Удаляет из списка сессии записи по набору позиций.
     * Удаление идёт от больших позиций к меньшим — иначе
     * после каждого удаления хвост списка съезжает и
     * следующая позиция укажет не на ту запись.
     */
    public void removeSessionCodes(Set<Integer> positions) {
        List<Integer> sorted = new ArrayList<>(positions);
        Collections.sort(sorted, Collections.reverseOrder());
        for (int pos : sorted) {
            sessionCodes.remove((int) pos);
        }
    }
}




