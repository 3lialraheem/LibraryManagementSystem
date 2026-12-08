package LibraryManagementSystem;

import java.time.LocalDate;

public class PremiumMember extends Member{
	
	private LocalDate subscriptionEnd;

	public PremiumMember(int id, String name, String phone, String email, LocalDate joinDate,
			LocalDate subscriptionEnd) {
		super(id, name, phone, email, joinDate);
		this.subscriptionEnd = subscriptionEnd;
	}

	public LocalDate getSubscriptionEnd() {
		return subscriptionEnd;
	}
	
	@Override
	public int getPriority() {
		return 1;
	}

	@Override
	public int getBorrowLimit() {
		return 6;
	}

	@Override
	public int getBorrowDays() {
		return 30;
	}

	public boolean isSubActive() {
        return LocalDate.now().isBefore(subscriptionEnd);
    }
	
	@Override
	public boolean canBorrow() {
		return isSubActive() && super.canBorrow();
	}
	
	public void renewSubscription(int months) {
        subscriptionEnd = subscriptionEnd.plusMonths(months);
    }
	
	@Override
	public String toFileString() {
		return "PremiumMember|" + getId() + "|" + getName() + "|" + getPhone() + "|" + getEmail() + "|" + getJoinDate()
				+ "|" + subscriptionEnd;
	}

	@Override
	public String toString() {
	    return getName() + " (ID: " + getId() + ", Premium)" 
	    		+ "\nPhone: " + getPhone() 
	    		+ "\nEmail: " + getEmail();
	}
}
