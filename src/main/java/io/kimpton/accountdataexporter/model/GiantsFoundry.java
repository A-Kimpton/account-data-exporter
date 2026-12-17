package io.kimpton.accountdataexporter.model;

import java.util.List;
import lombok.Value;

/** Giants' Foundry reward-shop state: reputation balance and the 15 purchasable moulds (all
 *  listed, locked ones included). The 18 free moulds aren't listed. */
@Value
public class GiantsFoundry
{
	int reputation;
	int mouldsUnlocked;
	int mouldsTotal;
	List<FoundryMould> moulds;
}
