# Grimoire of Law - Quick Reference

## What is this mod?
A contract system for Minecraft that enforces protection agreements with **permanent heart loss** as penalty.

## Quick Start Guide

### For Admins: Creating Contracts
```
/contract create <killer> <target> [hearts]
```
- `killer`: Player who can't kill the target
- `target`: Player being protected  
- `hearts`: Penalty (1-10, default: 2)

**Example:** `/contract create Steve Alex 3`
- Steve cannot kill Alex
- If Steve kills Alex: **-3 hearts permanently**

### For Players: Signing Contracts

1. **Get a contract** (from admin or another player)
2. **Hold it in your main hand**
3. **Run:** `/contract sign`
4. **Both parties must sign** for it to activate

### Viewing Contracts

**Right-click** while holding a contract to see:
- Who is the killer and target
- Who has signed (✓/✗)
- How many hearts will be lost
- If the contract is active

## Visual Guide

### Contract Item Name:
- `⚠ PENDING Protection Contract` - Not fully signed
- `⚡ ACTIVE Protection Contract` - Fully signed (has glint)

### Tooltip Info:
```
═══════════════════════
Killer: Steve ✓
Target: Alex ✓  
Penalty: 3 hearts
═══════════════════════
Status: ACTIVE
The contract is enforced!
```

## What Happens When a Contract is Violated?

### If Steve kills Alex (with active contract):

**Steve sees:**
```
═══════════════════════════════════
⚠ CONTRACT VIOLATION! ⚠
You killed Alex in violation of contract(s)!
PERMANENT PENALTY: -3 hearts
═══════════════════════════════════
```

**Everyone else sees:**
```
Steve violated a protection contract by killing Alex 
and lost 3 hearts permanently!
```

### The Penalty:
- ❤️ **Permanent heart loss** - doesn't go away on death
- 💀 **Persists forever** - until admin resets it
- 📚 **Stacks** - multiple contracts = more hearts lost

## Important Rules

✅ **Do:**
- Read contracts before signing
- Keep contracts in your inventory (they work from anywhere)
- Understand that signatures are binding

❌ **Don't:**
- Sign contracts you don't agree to
- Try to violate contracts (you WILL lose hearts)
- Drop contracts after signing (you won't have proof)

## Pro Tips

💡 **For Killers:**
- Make absolutely sure you want to sign before doing so
- Once signed, DO NOT kill the target
- Heart loss is PERMANENT

💡 **For Targets:**  
- Keep a copy of the signed contract as proof
- You're protected once both parties sign
- The contract enforces itself automatically

💡 **For Everyone:**
- Contracts work even if in a chest in your inventory
- Multiple violations stack penalties
- Right-click to view contract details anytime

## FAQ

**Q: Can I un-sign a contract?**
A: No. Signatures are permanent.

**Q: What if I kill someone by accident?**
A: The contract doesn't care about intent. You lose hearts.

**Q: Can I get my hearts back?**
A: Only an admin can reset your max health.

**Q: Do contracts work after I die?**
A: Yes! Contracts and penalties are permanent.

**Q: What if we both have contracts against each other?**
A: Both will be enforced. Don't fight!

**Q: Can I have multiple contracts?**
A: Yes! Penalties stack if you violate multiple contracts.

## Admin Commands

### Create Contract:
```bash
/contract create <killer> <target> [hearts]
```

### Force Sign (skip signatures):
```bash
/contract forcesign
```

### Check Player's Max Health:
```bash
/attribute <player> minecraft:generic.max_health get
```

### Reset Max Health:
```bash
/attribute <player> minecraft:generic.max_health base set 20
```

## Troubleshooting

**Contract not working?**
- Check that both parties signed (✓ on tooltip)
- Ensure contract is in an inventory
- Verify names match exactly

**Lost too many hearts?**
- Check how many contracts you violated
- Ask admin to check server logs
- Penalties stack - each violation counts

**Can't sign contract?**
- Make sure you're holding it in main hand
- Verify you're listed as killer or target
- Check if you already signed

## Contract States

| Icon | Status | What it means |
|------|--------|---------------|
| ⚠ | PENDING | One or both parties haven't signed |
| ⚡ | ACTIVE | Both signed - contract enforced! |
| ✓ | Signed | This party has signed |
| ✗ | Not Signed | This party hasn't signed yet |

## Remember:

> **Contracts are BINDING. Penalties are PERMANENT.**
> 
> Think carefully before signing!

---

*For full documentation, see TESTING_GUIDE.md*
