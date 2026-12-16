

var pagestatus = 0;
var paginationindex = 0;
var originalcollection = [];
var QUERY = firebase.firestore().collection('ShopsAgents').orderBy('date', 'desc');
var lastVisible = null;
var SerialNumber = 0;
var UserListTable = document.getElementById('UserListTable');
var NoProduct = document.getElementById('NoProduct');
var NextBt = document.getElementById("next");
var PrevBt = document.getElementById("previous");
var RenderTableBody = document.getElementById('RenderTableBody');

UserListTable.classList.add('d-none');
NoProduct.classList.remove('d-none');

function renderShopsAgents() {
    pagestatus = 0;
    paginationindex = 0;
    originalcollection = [];
    QUERY = firebase.firestore().collection('ShopsAgents').orderBy('date', 'desc');
    SerialNumber = 0;
    RenderTableBody.innerHTML = '';
    QUERY.limit(10).get().then((querySnapsot) => {
        lastVisible = querySnapsot.docs[querySnapsot.size - 1];
        return querySnapsot.docs.map((doc) => {
            return {
                docid: doc.id,
                serNo: ++SerialNumber,
                ...doc.data()
            }
        })
    }).then((collection) => {
        if (collection.length > 0) {
            UserListTable.classList.remove('d-none');
            NoProduct.classList.add('d-none');
            PrevBt.classList.remove('d-none');
            NextBt.classList.remove('d-none');
            originalcollection[pagestatus] = collection;
            renderTable(originalcollection, pagestatus);
        } else {
            UserListTable.classList.add('d-none');
            NoProduct.classList.remove('d-none');
            PrevBt.classList.add('d-none');
            NextBt.classList.add('d-none');
        }
    })
}


// function renderTable(Data, status) {
//     RenderTableBody.innerHTML = '';
//     Data[status].forEach((data) => {
//         $("#RenderTableBody").append(`
//             <tr id="${data.docid}-remove" style="cursor:pointer;" onclick="clickToOpenUsersForm('${data.docid}')">
//                 <td>${data.serNo}</td>
//                 <td>${data.code}</td>
//                 <td>${data.type}</td>
//                 <td>${data.subType}</td>
//                 <td ${ data.type === 'shop' && data.subType === 'referral' ? '' : 'd-none'}>
//                     <div class="form-check form-switch">
//                         <input class="form-check-input" type="checkbox" ${data.flag === true ? 'checked' : '' } onchange="changetheDocumentFlag('${data.docid}')" role="switch" id="ref-toogle-${data.docid}">
//                         <label class="form-check-label" id="valueToogleFlag" for="ref-toogle-${data.docid}"> ${data.flag === true ? 'Enable' : 'Disable' }</label>
//                     </div>
//                 </td>
//             </tr>    
//         `);
//     })
// }


const checkUserCount = async (docid) => {
    const docRef = await firebase.firestore().collection("ShopsAgents").doc(docid).collection("Users");
    const querySnapshot = await docRef.get();
    return querySnapshot.size;
}

function renderTable(Data, status) {
    console.log(Data);
    RenderTableBody.innerHTML = '';
    Data[status].forEach(async (data) => {
        const userCount = await checkUserCount(data.docid);
        const isChecked = data.flag === true ? 'checked' : '';
        const flagLabel = data.flag === true ? 'E' : 'D';
        const rowHtml = `
            <tr id="${data.docid}-remove" style="cursor:pointer;">
                <th>${data.serNo}</th>
                <td>${data.code}</td> 
                <td>${data.name}</td> 
                <td>${userCount}</td> 
                <td>
                    <div class="mx-3">
                        <div class="form-check form-switch">
                            <input class="form-check-input" onchange="updateFlagInFirestore('${data.docid}', this.checked);" type="checkbox" ${isChecked} role="switch" id="ref-toggle-${data.docid}">
                            <label class="form-check-label" id="flag-label-${data.docid}" for="ref-toggle-${data.docid}">${flagLabel}</label>
                        </div>
                    </div>
                </td> 
                <td>
                    <button type="button" class="btn btn-sm shadow-none rounded-0 btn-danger" id="${data.docid}" onclick="DeleteAgent('${data.docid}')">
                        <i class="fas fa-trash-alt"></i>
                    </button>
                </td>
            </tr>    
        `;
        $("#RenderTableBody").append(rowHtml);
    });
}

function DeleteAgent(docid) {
    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this data",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection("ShopsAgents").doc(docid).delete().then(function () {
            document.getElementById(`${docid}-remove`).remove();
            swal("Successfull", "Document Deleted ", "success")
        }).catch(function (e) {
            console.error("Error removing document: ", e)
        })
    });

}

async function updateFlagInFirestore(docid, flag) {
    try {
        const flagLabel = flag ? 'E' : 'D';
        document.getElementById(`flag-label-${docid}`).innerText = flagLabel;

        // Update flag in the 'Coupons' collection
        const couponsSnapshot = await firebase.firestore().collection('Coupons').where('agentDocId', '==', docid).get();
        const batch = firebase.firestore().batch();
        couponsSnapshot.forEach((doc) => {
            batch.update(doc.ref, { flag: flag });
        });
        await batch.commit();
        console.log(`All related coupon documents updated with flag: ${flag}`);

        // Update flag in the 'ShopsAgents' collection
        await firebase.firestore().collection('ShopsAgents').doc(docid).update({ flag: flag });
        console.log(`Document ${docid} successfully updated with flag: ${flag}`);
    } catch (error) {
        console.error(`Error updating document ${docid}:`, error);
    }
}



renderShopsAgents();

function clickToOpenUsersForm(docid) {
    localStorage.setItem("CouponDocumentId", docid);
    window.location.href = `./coupon-userforms.html`;
}

function nextPage() {
    tempcollection = [];

    console.log(pagestatus)

    if (pagestatus === paginationindex) {
        paginationindex++;
        pagestatus++;

        QUERY.startAfter(lastVisible).limit(10)
            .get().then((querySnapshot) => {
                querySnap = querySnapshot.size
                if (querySnapshot.size === 0) {
                    NextBt.disabled = true;
                    swal("There is no data is available")
                }
                else {
                    RenderTableBody.innerHTML = '';
                    lastVisible = querySnapshot.docs[querySnapshot.size - 1];
                    querySnapshot.forEach((doc) => {
                        tempcollection.push({
                            id: doc.id,
                            serNo: ++SerialNumber,
                            ...doc.data()
                        });

                    });
                    originalcollection[pagestatus] = tempcollection;
                    renderTable(originalcollection, pagestatus);
                }
            })
        console.log(pagestatus)

    }
    else {
        if (originalcollection.length - 1 !== pagestatus) {
            RenderTableBody.innerHTML = '';
            renderTable(originalcollection, pagestatus + 1);
            pagestatus++;
            NextBt.disabled = false;
        }
        else {
            NextBt.disabled = true;
            swal("There is no data is available")
        }
        console.log(pagestatus)


    }
    PrevBt.disabled = false;
}


function previousPage() {

    NextBt.disabled = false;
    if (pagestatus > 0) {
        RenderTableBody.innerHTML = '';
        pagestatus--;
        renderTable(originalcollection, pagestatus);
        if (originalcollection.length === 1 && pagestatus === 0) {
            NextBt.disabled = true;
        } else {
            NextBt.disabled = false;
        }
    }

    if (pagestatus === 0) {
        PrevBt.disabled = true;
    }

};

$("#shopagent-toogle").on('change', function () {
    $("#shopagent-toogle-label").html(`${$(this).is(":checked") === true ? 'Enable' : 'Disable'}`);
});

async function clickToCheckCode() {
    var code = $("#agentCouponCode").val().trim();
    console.log(code);

    // Clear previous errors
    $(".error-ref-code").addClass("d-none");

    if (code === '') {
        $(".error-ref-code").removeClass("d-none").html(`<span class="text-danger">Yoooo.. Please make sure to Enter any code like as " HK2018 " </span>`);
        return;
    }

    try {
        const fromShopAgents = await firebase.firestore().collection('ShopsAgents').where('code', '==', code).get();
        const fromCoupons = await firebase.firestore().collection('Coupons').where('code', '==', code).get();

        const codeExists = !fromShopAgents.empty || !fromCoupons.empty;

        if (codeExists) {
            // Show error message and clear the input field
            $(".error-ref-code").removeClass("d-none").html(`<span class="text-danger">Nooo.. The code "${code}" is already in use. Please choose a different code.</span>`);
            $("#agentCouponCode").val('');
        } else {
            // Show success message
            $(".error-ref-code").removeClass("d-none").html(`<span class="text-success">Yeah.. You can go with this code. "${code}" is available.</span>`);
            document.getElementById('handleToAddShopAgent').disabled = false;
        }


        console.log(`ShopsAgents size: ${fromShopAgents.size}`);
        console.log(`Coupons size: ${fromCoupons.size}`);

    } catch (error) {
        console.error("Error checking code: ", error);
    }
}


function handleToAddShopAgent(bid) {

    var Flag = document.getElementById('shopagent-toogle');
    var Name = document.getElementById('userName');
    var Code = document.getElementById('agentCouponCode');

    document.querySelector('.error-username').classList.add('d-none');
    document.querySelector('.error-username').classList.add('d-none');

    if (Name.value === '') {
        document.querySelector('.error-username').classList.remove('d-none');
        document.querySelector('.error-username').innerHTML = '<span class="text-danger">Please Enter Your Name</span>';
        return;
    }

    if (Code.value === '') {
        $(".error-ref-code").removeClass("d-none").html(`<span class="text-danger">Yoooo.. Please make sure to Enter any code like as " HK2018 " </span>`);
        return;
    }

    firebase.firestore().collection('ShopsAgents').add({
        name: Name.value,
        code: Code.value,
        flag: Flag.checked,
        date: firebase.firestore.Timestamp.fromDate(new Date()),
    }).then(() => {
        $("#add-shop-agent").modal('hide');
        swal("Ooooo", "ShopAgent Added Successfully", "success").then(() => {
            Name.value = '';
            Code.value = '';
            Flag.checked = true;
            document.getElementById('handleToAddShopAgent').disabled = true;
            renderShopsAgents();
        })
    })

}