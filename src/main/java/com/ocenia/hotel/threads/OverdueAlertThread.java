package com.ocenia.hotel.threads;

import com.ocenia.hotel.model.Customer;
import com.ocenia.hotel.repository.DataStore;
import com.ocenia.hotel.util.Constants;
import com.ocenia.hotel.util.Logger;

/**
 * Checks for overdue checkouts and logs alerts.
 */
public class OverdueAlertThread extends Thread {

    public OverdueAlertThread() {
        super("OverdueAlertThread");
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            try {
                Thread.sleep(Constants.OVERDUE_CHECK_INTERVAL);

                for (Customer c : DataStore.getInstance().getCustomers()) {
                    if (c.isOverdue()) {
                        Logger.log("OVERDUE", "⚠ Overdue: " + c.getName()
                                + " in room " + c.getRoomNumber()
                                + " (expected checkout: " + c.getExpectedCheckOut() + ")");
                    }
                }
            } catch (InterruptedException e) {
                interrupt();
            }
        }
    }
}
