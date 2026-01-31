# Grimoire of Law - Contract Testing Guide

## Overview
This mod adds a protection contract system where players can create legally binding contracts that penalize killers with permanent heart loss.

## Commands

### 1. Create a Contract
```
/contract create <killer> <target> [heartLoss]
```
- `<killer>`: The player who is forbidden from killing the target
- `<target>`: The player who is being protected
- `[heartLoss]`: Optional. Number of hearts the killer loses if they violate the contract (1-10, default: 2)

**Example:**
```
/contract create Alice Bob 3
```
Creates a contract where Alice cannot kill Bob, or she loses 3 hearts permanently.

### 2. Sign a Contract
```
/contract sign
```
- Hold a contract in your main hand
- Run this command to sign it
- Both the killer and target must sign for the contract to become active

### 3. Force Sign (Admin Only)
```
/contract forcesign
```
- Requires permission level 2
- Immediately activates a contract without requiring both signatures

## Testing Procedure

### Test 1: Basic Contract Creation
1. Start a test world
2. Create two test players or use a friend: Player1 (killer) and Player2 (target)
3. Run: `/contract create Player1 Player2 2`
4. Check that you receive a contract item
5. Look at the item tooltip - it should show:
   - Killer: Player1 ✗
   - Target: Player2 ✗
   - Penalty: 2 hearts
   - Status: PENDING

### Test 2: Contract Signing
1. Give the contract to Player1
2. Have Player1 hold the contract and run: `/contract sign`
3. They should see: "You signed the contract as the KILLER!"
4. Check tooltip - Killer should now show ✓
5. Give the contract to Player2
6. Have Player2 hold the contract and run: `/contract sign`
7. They should see: "You signed the contract as the TARGET!"
8. Both should receive: "THE CONTRACT IS NOW ACTIVE!"
9. The contract item should now have an enchantment glint

### Test 3: Contract Viewing
1. Right-click while holding a contract
2. A GUI should open showing:
   - Contract details
   - Killer and Target names with signature status
   - Penalty amount
   - Current status (ACTIVE/PENDING)

### Test 4: Contract Enforcement
1. Create and fully sign a contract: `/contract create Player1 Player2 2`
2. Sign it with both players
3. Have Player1 kill Player2
4. Check that:
   - Player1 receives a message: "⚠ CONTRACT VIOLATION! ⚠"
   - Player1 loses 2 hearts permanently
   - All players are notified of the violation
5. Check Player1's max health - it should be reduced by 4 HP (2 hearts)

### Test 5: Multiple Contracts
1. Create multiple contracts with the same killer/target pair
2. Fully sign all of them
3. Have the killer violate the contracts by killing the target
4. Verify that ALL contracts are enforced and penalties stack

### Test 6: Heart Loss Persistence
1. Create and violate a contract
2. Relog or restart the server
3. Check that the heart loss persists
4. The player should still have reduced max health

## Expected Behaviors

### Contract States
- **Unsigned**: Neither party has signed - contract is inactive
- **Partially Signed**: One party has signed - contract is inactive
- **Fully Signed**: Both parties have signed - contract is ACTIVE ⚡

### Visual Indicators
- Unsigned contracts: Normal appearance
- Fully signed contracts: Enchantment glint effect
- Contract name shows status: "⚡ ACTIVE" or "⚠ PENDING"

### Contract Violations
When a violation occurs:
1. The killer loses hearts permanently
2. The killer receives a dramatic notification
3. All online players are notified
4. The violation is logged to the server log
5. Multiple contracts stack their penalties

### Heart Loss Mechanics
- Each heart = 2 health points
- Heart loss is PERMANENT and persists across sessions
- Heart loss stacks if multiple contracts are violated
- Minimum health is 2 HP (1 heart) - players cannot be reduced below this

## Troubleshooting

### Contract not working?
1. Ensure both parties have signed (check tooltip)
2. Check that the names match exactly (case-sensitive)
3. Verify the contract is in someone's inventory when the kill happens

### Commands not working?
1. Ensure you have permission level 2 for /contract create and /contract forcesign
2. Check that player names are spelled correctly
3. Use Tab completion to ensure correct names

### Heart loss not applying?
1. Check server logs for "Contract violation detected" message
2. Verify the contract was fully signed
3. Ensure the attacker and victim names match the contract

## Debug Commands

To check a player's current max health:
```
/attribute @p minecraft:generic.max_health get
```

To manually reset a player's max health:
```
/attribute @p minecraft:generic.max_health base set 20
```

## Advanced Testing

### Test Contract Stacking
1. Create 3 contracts: Player1 → Player2, each with 2 hearts penalty
2. Sign all 3 contracts
3. Have Player1 kill Player2
4. Verify Player1 loses 6 hearts total (3 contracts × 2 hearts)

### Test Edge Cases
1. Create a contract where a player is both killer and target
2. Try to sign a contract you're not part of
3. Try to sign the same contract twice
4. Test with offline players

### Test Permissions
1. Try running /contract create without permission level 2
2. Verify /contract sign works for all players
3. Verify /contract forcesign requires admin

## Known Limitations

1. Contracts must be in a player's inventory to be enforced (not in chests)
2. Player names are case-sensitive
3. Contracts only work for direct PvP kills (not environmental deaths)
4. Heart loss has a minimum of 1 heart (players can't go below 2 HP)

## Success Criteria

A successful test means:
✓ Contracts can be created with custom penalties
✓ Both parties can sign contracts
✓ Fully signed contracts show enchantment glint
✓ Contract GUI displays all information correctly
✓ Contract violations apply permanent heart loss
✓ Heart loss persists across sessions
✓ Multiple contracts stack their penalties
✓ All players are notified of violations
✓ Commands work as expected
